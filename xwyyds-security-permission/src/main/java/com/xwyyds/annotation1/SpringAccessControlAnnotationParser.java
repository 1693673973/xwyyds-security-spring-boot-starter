package com.xwyyds.annotation1;

import com.xwyyds.interceptor1.AccessControlInfo;
import com.xwyyds.interceptor1.PermissionAccessControlInfo;
import com.xwyyds.interceptor1.RoledAccessControlInfo;
import org.jspecify.annotations.Nullable;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Set;

public class SpringAccessControlAnnotationParser implements AccessControlAnnotationParser {

    public final static Set<Class<? extends Annotation>> ACCESS_CONTROL_ANNOTATIONS = Set.of(PermissionAccessControl.class, RoledAccessControl.class);

    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return AnnotationUtils.isCandidateClass(targetClass, ACCESS_CONTROL_ANNOTATIONS);
    }

    @Override
    public @Nullable Collection<AccessControlInfo> parseAccessControlInfos(AnnotatedElement element) {

        Collection<AccessControlInfo> acInfos = parseAccessControlInfos(element, false);

        if (acInfos != null && acInfos.size() > 1) {
            Collection<AccessControlInfo> local = parseAccessControlInfos(element, true);
            if (local != null) {
                return local;
            }
        }
        return acInfos;
    }


    private @Nullable Collection<AccessControlInfo> parseAccessControlInfos(AnnotatedElement element, boolean localOnly) {
        Collection<? extends Annotation> annotations = localOnly ?
                AnnotatedElementUtils.getAllMergedAnnotations(element, ACCESS_CONTROL_ANNOTATIONS) :
                AnnotatedElementUtils.findAllMergedAnnotations(element, ACCESS_CONTROL_ANNOTATIONS);
        if (annotations.isEmpty()) {
            return null;
        }
        Collection<AccessControlInfo> acInfos = new ArrayList<>(annotations.size());
        for (Annotation annotation : annotations) {
            acInfos.add(getAccessControlInfo(annotation));
        }
        return acInfos;
    }
    //TODO 支持自定义 ControlAnnotation
    private AccessControlInfo getAccessControlInfo(Annotation accessControlAnnotation) {
        if (accessControlAnnotation instanceof RoledAccessControl roledAccessControl) {
            String[] requiredRoleNames = roledAccessControl.hasRoles();
            return new RoledAccessControlInfo(Set.of(requiredRoleNames), roledAccessControl.mode());
        }
        else if (accessControlAnnotation instanceof PermissionAccessControl permissionAccessControl) {
            String[] requiredPermissions = permissionAccessControl.hasPermissions();
            return new PermissionAccessControlInfo(Set.of(requiredPermissions), permissionAccessControl.mode());
        }
        throw new IllegalStateException();
    }

}

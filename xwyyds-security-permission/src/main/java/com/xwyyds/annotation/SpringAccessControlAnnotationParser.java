package com.xwyyds.annotation;

import com.xwyyds.interceptor.AccessControlAttribute;
import org.jspecify.annotations.Nullable;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class SpringAccessControlAnnotationParser implements AccessControlAnnotationParser {

    private final static Set<Class<? extends Annotation>> ACCESS_CONTROL_ANNOTATIONS = Set.of(PermissionAccessControl.class, RoledAccessControl.class);


    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return AnnotationUtils.isCandidateClass(targetClass, ACCESS_CONTROL_ANNOTATIONS);
    }

    @Override
    public @Nullable Collection<AccessControlAttribute> parseAccessControlAnnotations(AnnotatedElement element) {
        Collection<AccessControlAttribute> attributes = parseAccessControlAnnotations(element, false);
        if (attributes != null && attributes.size() > 1) {
            parseAccessControlAnnotations(element, true);
        }
        return attributes;
    }

    private @Nullable Collection<AccessControlAttribute> parseAccessControlAnnotations(AnnotatedElement element, boolean localOnly) {
        Collection<? extends Annotation> annotations = localOnly ?
                AnnotatedElementUtils.getAllMergedAnnotations(element, ACCESS_CONTROL_ANNOTATIONS) :
                AnnotatedElementUtils.findAllMergedAnnotations(element, ACCESS_CONTROL_ANNOTATIONS);

        if (annotations.isEmpty()) {
            return null;
        }

        return List.of();
    }

}

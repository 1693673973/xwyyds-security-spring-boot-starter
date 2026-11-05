package com.xwyyds.annotation1;

import com.xwyyds.interceptor1.DataPermissionControlInfo;
import org.jspecify.annotations.Nullable;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.reflect.AnnotatedElement;

public class SpringDataPermissionControlAnnotationParser implements DataPermissionControlAnnotationParser {

    @Override
    public boolean isCandidateClass(Class<?> targeClass) {
        return AnnotationUtils.isCandidateClass(targeClass, DataPermissionControl.class);
    }

    @Override
    public @Nullable DataPermissionControlInfo parseDataPermissionControlInfo(AnnotatedElement element) {
        AnnotationAttributes attributes = AnnotatedElementUtils.findMergedAnnotationAttributes(element, DataPermissionControl.class, true, false);
        if (attributes != null) {
            return parseDataPermissionControlInfo(attributes);
        }
        return null;
    }

    private DataPermissionControlInfo parseDataPermissionControlInfo(AnnotationAttributes attributes) {
        String resource = attributes.getString("resource");
        String action = attributes.getString("action");
        DataPermissionControl.Mode mode = attributes.getEnum("mode");
        return new DataPermissionControlInfo(resource, action, mode);
    }

}

package com.xwyyds.annotation1;

import com.xwyyds.interceptor1.DataPermissionControlInfo;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.AnnotatedElement;

public interface DataPermissionControlAnnotationParser {

    default boolean isCandidateClass(Class<?> targeClass) {
        return true;
    }

    @Nullable DataPermissionControlInfo parseDataPermissionControlInfo(AnnotatedElement element);
}

package com.xwyyds.annotation;

import com.xwyyds.interceptor.PermissionControlAttribute;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.AnnotatedElement;
import java.util.Collection;

public interface PermissionAnnotationParser {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    @Nullable Collection<PermissionControlAttribute> parsePermissionAnnotations(AnnotatedElement element);

}

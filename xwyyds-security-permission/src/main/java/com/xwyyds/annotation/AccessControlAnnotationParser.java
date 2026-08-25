package com.xwyyds.annotation;

import com.xwyyds.interceptor.AccessControlAttribute;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.Collection;

public interface AccessControlAnnotationParser {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

//    @Nullable Collection<AccessControlAttribute> parseAccessControlAnnotations(Class<?> type);

    @Nullable Collection<AccessControlAttribute> parseAccessControlAnnotations(AnnotatedElement element);


}

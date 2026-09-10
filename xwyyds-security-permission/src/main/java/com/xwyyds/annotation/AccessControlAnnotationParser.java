package com.xwyyds.annotation;

import com.xwyyds.interceptor.AccessControlInfo;
import org.jspecify.annotations.Nullable;
import java.lang.reflect.AnnotatedElement;
import java.util.Collection;

@FunctionalInterface
public interface AccessControlAnnotationParser {

    default boolean isCandidateClass(Class<?> targetClass) {
        return true;
    }

    @Nullable Collection<AccessControlInfo> parseAccessControlInfos(AnnotatedElement element);

}

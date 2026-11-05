package com.xwyyds.annotation1;

import com.xwyyds.interceptor1.AccessControlInfo;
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

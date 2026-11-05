package com.xwyyds.interceptor1;

import com.xwyyds.scope.Scope;
import org.jspecify.annotations.Nullable;

public interface DataPermissionProcessor {

    Object processWithReturnValue(Object value, @Nullable Scope scope);


    Object processWithRemote(@Nullable Scope scope);
}

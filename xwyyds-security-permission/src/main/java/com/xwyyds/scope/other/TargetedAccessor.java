package com.xwyyds.scope.other;

import org.jspecify.annotations.Nullable;

public interface TargetedAccessor {

    Class<?> @Nullable [] getSpecificTargetClasses();
}

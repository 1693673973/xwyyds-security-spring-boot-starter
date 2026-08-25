package com.xwyyds.scope.evaluate;

import com.xwyyds.scope.other.PropertyAccessor;
import com.xwyyds.scope.other.ResourceProperties;
import com.xwyyds.scope.other.TypeConverter;

import java.util.List;

public interface ScopeEvaluateContext {

    ResourceProperties getResourceProperties();

    List<PropertyAccessor> getPropertyAccessors();

    TypeConverter getTypeConverter();

}

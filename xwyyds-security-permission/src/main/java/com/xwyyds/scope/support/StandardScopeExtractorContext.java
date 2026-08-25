package com.xwyyds.scope.support;


import com.xwyyds.scope.other.ScopeExtractorContext;
import com.xwyyds.scope.other.TypeConverter;

public class StandardScopeExtractorContext implements ScopeExtractorContext {

    private TypeConverter typeConverter;

    @Override
    public TypeConverter getTypeConverter() {
        return this.typeConverter;
    }

    public void setTypeConverter(TypeConverter typeConverter) {
        this.typeConverter = typeConverter;
    }
}

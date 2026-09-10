package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ResourceAttributes;
import com.xwyyds.scope.parse.ScopeParserContext;

public class StandardScopeParserContext implements ScopeParserContext {

    private ResourceAttributes resourceAttributes;

    @Override
    public ResourceAttributes getResourceAttributes() {
        return this.resourceAttributes;
    }

    @Override
    public void setResourceAttributes(ResourceAttributes resourceAttributes) {
        this.resourceAttributes = resourceAttributes;
    }
}

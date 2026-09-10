package com.xwyyds.scope.parse;

import com.xwyyds.scope.other.ResourceAttributes;

public interface ScopeParserContext {

    ResourceAttributes getResourceAttributes();

    void setResourceAttributes(ResourceAttributes resourceAttributes);
}

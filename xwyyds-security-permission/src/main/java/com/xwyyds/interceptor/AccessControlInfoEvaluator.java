package com.xwyyds.interceptor;

import com.xwyyds.AccessControlException;

public interface AccessControlInfoEvaluator {

    boolean evaluate(AccessControlInfo accessControlInfo) throws AccessControlException;

    boolean support(AccessControlInfo accessControlInfo);
}

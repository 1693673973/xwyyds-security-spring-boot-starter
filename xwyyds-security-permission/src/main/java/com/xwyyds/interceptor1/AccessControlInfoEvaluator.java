package com.xwyyds.interceptor1;

import com.xwyyds.AccessControlException;

public interface AccessControlInfoEvaluator {

    boolean evaluate(AccessControlInfo accessControlInfo) throws AccessControlException;

    boolean support(AccessControlInfo accessControlInfo);
}

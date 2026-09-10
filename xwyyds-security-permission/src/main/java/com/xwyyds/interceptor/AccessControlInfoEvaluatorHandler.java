package com.xwyyds.interceptor;

import com.xwyyds.AccessControlException;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;

public class AccessControlInfoEvaluatorHandler {

    private @Nullable Collection<AccessControlInfoEvaluator> accessControlInfoEvaluators;


    public AccessControlInfoEvaluatorHandler() {
        this.accessControlInfoEvaluators = new ArrayList<>(2);
    }

    public AccessControlInfoEvaluatorHandler(@Nullable Collection<AccessControlInfoEvaluator> accessControlInfoEvaluators) {
        this.accessControlInfoEvaluators = accessControlInfoEvaluators;
    }

    public void add(AccessControlInfoEvaluator evaluator) {
        this.accessControlInfoEvaluators.add(evaluator);
    }

    public void evaluate(AccessControlInfo accessControlInfo) throws AccessControlException {
        for (AccessControlInfoEvaluator evaluator : accessControlInfoEvaluators) {
            if (evaluator.support(accessControlInfo)) {
                if (evaluator.evaluate(accessControlInfo)) {
                    System.out.println("访问校验通过" + accessControlInfo.accessControlType().getName());
                    break;
                }
                else {
                    throw new IllegalStateException("您没有权限访问");
                }
            }
        }
//        throw new IllegalStateException("未找到支持的AccessControlEvaluator");
    }
}

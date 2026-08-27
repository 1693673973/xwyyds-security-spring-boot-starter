package com.xwyyds.interceptor;

import java.lang.annotation.Annotation;

public interface AccessControlInfo {

    Class<? extends Annotation> accessControlType();

}

package com.xwyyds.interceptor1;

import java.lang.annotation.Annotation;

public interface AccessControlInfo {

    Class<? extends Annotation> accessControlType();

}

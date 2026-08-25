package com.xwyyds.event;

import com.xwyyds.Authentication;
import com.xwyyds.exception.AuthenticationException;

/**
 * 所有认证失败事件的基类
 */
public abstract class AbstractAuthenticationFailureEvent extends AbstractAuthenticationEvent {

    private final AuthenticationException exception;

    public AbstractAuthenticationFailureEvent(Authentication authentication, AuthenticationException exception) {
        super(authentication);
        this.exception = exception;
    }

    public AuthenticationException getException() {
        return this.exception;
    }

}

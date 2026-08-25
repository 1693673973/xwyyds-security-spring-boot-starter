package com.xwyyds.event;

import com.xwyyds.Authentication;
import com.xwyyds.exception.AuthenticationException;

public class AuthenticationFailureBadCredentialsEvent extends AbstractAuthenticationFailureEvent{

    public AuthenticationFailureBadCredentialsEvent(Authentication authentication, AuthenticationException exception) {
        super(authentication, exception);
    }
}

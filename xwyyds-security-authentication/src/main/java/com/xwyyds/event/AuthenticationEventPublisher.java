package com.xwyyds.event;

import com.xwyyds.Authentication;
import com.xwyyds.exception.AuthenticationException;

public interface AuthenticationEventPublisher {

    void publishAuthenticationSuccessEvent(Authentication authentication);

    void publishAuthenticationFailureEvent(AuthenticationException exception, Authentication authentication);
}

package com.xwyyds.event;

import com.xwyyds.Authentication;

public class AuthenticationSuccessEvent extends AbstractAuthenticationEvent{

    public AuthenticationSuccessEvent(Authentication authentication) {
        super(authentication);
    }
}

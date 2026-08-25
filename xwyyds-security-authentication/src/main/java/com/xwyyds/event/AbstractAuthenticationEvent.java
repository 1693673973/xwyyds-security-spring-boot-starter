package com.xwyyds.event;

import com.xwyyds.Authentication;
import org.springframework.context.ApplicationEvent;

/**
 * 所有认证事件的基类
 */
public abstract class AbstractAuthenticationEvent extends ApplicationEvent {

    public AbstractAuthenticationEvent(Authentication authentication) {
        super(authentication);
    }

    public Authentication getAuthentication() {
        return (Authentication) super.getSource();
    }

}

package com.xwyyds.event;

import com.xwyyds.Authentication;
import com.xwyyds.exception.AuthenticationException;
import com.xwyyds.exception.BadCredentialsException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.util.Assert;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

public class DefaultAuthenticationEventPublisher implements AuthenticationEventPublisher, ApplicationEventPublisherAware {

    private ApplicationEventPublisher applicationEventPublisher;

    private final Map<String, Constructor<? extends AbstractAuthenticationFailureEvent>> exceptionMapping = new HashMap<>();

    public DefaultAuthenticationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        Assert.notNull(applicationEventPublisher, "applicationEventPublisher may not be null");
        this.applicationEventPublisher = applicationEventPublisher;

        addMapping(BadCredentialsException.class.getName(), AuthenticationFailureBadCredentialsEvent.class);

    }

    private void addMapping(String exceptionName, Class<? extends AbstractAuthenticationFailureEvent> eventClass) {
        try {
            Constructor<? extends AbstractAuthenticationFailureEvent> constructor = eventClass.getConstructor(AuthenticationException.class, Authentication.class);
            this.exceptionMapping.put(exceptionName, constructor);
        } catch (NoSuchMethodException exp) {
            throw new RuntimeException(exp.getMessage());
        }
    }

    @Override
    public void publishAuthenticationSuccessEvent(Authentication authentication) {
        this.applicationEventPublisher.publishEvent(new AuthenticationSuccessEvent(authentication));
    }

    /**
     * 根据异常发布相应的失败事件
     */
    @Override
    public void publishAuthenticationFailureEvent(AuthenticationException exception, Authentication authentication) {

        Constructor<? extends AbstractAuthenticationFailureEvent> constructor = this.exceptionMapping.get(exception.getClass().getName());
        if (constructor != null) {
            try {
                AbstractAuthenticationFailureEvent event = constructor.newInstance(authentication);
                this.applicationEventPublisher.publishEvent(event);
            } catch (Exception e) {
                //忽略
            }
        }
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}

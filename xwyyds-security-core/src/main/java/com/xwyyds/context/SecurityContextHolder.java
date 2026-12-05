package com.xwyyds.context;


import org.springframework.util.Assert;

public final class SecurityContextHolder {

    private static final ThreadLocal<SecurityContext> contextHolder = ThreadLocal.withInitial(SecurityContextImpl::new);

    private SecurityContextHolder() {
    }

    public static SecurityContext getContext() {
        return contextHolder.get();
    }

    public static void setContext(SecurityContext context) {
        Assert.notNull(context, "securityContext must not be null!");
        contextHolder.set(context);
    }

    public static void clearContext() {
        contextHolder.remove();
    }
}

package com.xwyyds.support;

import com.xwyyds.GrantedPermission;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public class SMSAuthenticationToken extends AbstractAuthenticationToken {

    private Object principal;

    private @Nullable Object credentials;

    public SMSAuthenticationToken(Object principal,@Nullable Object credentials) {
        super(null);
        this.principal = principal;
        this.credentials = credentials;
    }

    public SMSAuthenticationToken(Object principal, @Nullable Object credentials, Collection<GrantedPermission> permissions) {
        super(permissions);
        this.principal = principal;
        this.credentials = credentials;
    }

    @Override
    public Object getPrincipal() {
        return this.principal;
    }

    public void setPrincipal(Object principal) {
        this.principal = principal;
    }

    @Override
    public @Nullable Object getCredentials() {
        return this.credentials;
    }

    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
        this.credentials = null;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) {
        if (isAuthenticated) {
            throw new IllegalStateException();
        }
        super.setAuthenticated(false);
    }
}

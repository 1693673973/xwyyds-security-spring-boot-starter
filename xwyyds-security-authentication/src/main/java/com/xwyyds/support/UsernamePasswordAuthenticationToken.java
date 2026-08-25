package com.xwyyds.support;

import com.xwyyds.GrantedPermission;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public class UsernamePasswordAuthenticationToken extends AbstractAuthenticationToken {

    private Object principal;

    private @Nullable Object credentials;

    //尚未认证前
    public UsernamePasswordAuthenticationToken(Object principal, @Nullable Object credentials) {
        super(null);
        this.principal = principal;
        this.credentials = credentials;
        this.setAuthenticated(false);
    }

    //认证成功后
    public UsernamePasswordAuthenticationToken(Object principal, @Nullable Object credentials, Collection<GrantedPermission> permissions) {
        super(permissions);
        this.principal = principal;
        this.credentials = credentials;
        super.setAuthenticated(true);
    }

    @Override
    public @Nullable Object getPrincipal() {
        return null;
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

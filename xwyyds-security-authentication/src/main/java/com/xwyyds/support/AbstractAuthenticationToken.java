package com.xwyyds.support;

import com.xwyyds.Authentication;
import com.xwyyds.CredentialsContainer;
import com.xwyyds.GrantedPermission;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

/**
 * 所有token认证方式的认证主体的基类
 */
public abstract class AbstractAuthenticationToken implements Authentication, CredentialsContainer {

    private @Nullable Object details;

    private boolean authenticated;

    private final Collection<GrantedPermission> permissions;

    public AbstractAuthenticationToken(@Nullable Collection<GrantedPermission> permissions) {
        this.permissions = Objects.requireNonNullElse(permissions, Collections.emptyList());
    }

    @Override
    public @Nullable Object getDetails() {
        return this.details;
    }

    public void setDetails(@Nullable Object details) {
        this.details = details;
    }

    @Override
    public boolean isAuthenticated() {
        return this.authenticated;
    }

    public void setAuthenticated(boolean isAuthenticated) {
        this.authenticated = isAuthenticated;
    }

    @Override
    public Collection<? extends GrantedPermission> getPermissions() {
        return this.permissions;
    }

    @Override
    public void eraseCredentials() {
        eraseSecret(getPrincipal());
        eraseSecret(getCredentials());
        eraseSecret(getDetails());
    }
    private void eraseSecret(@Nullable Object secret) {
        if (secret instanceof CredentialsContainer container) {
            container.eraseCredentials();
        }
    }

}

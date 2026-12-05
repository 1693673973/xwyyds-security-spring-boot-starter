package com.xwyyds.context;

import com.xwyyds.Authentication;
import org.jspecify.annotations.Nullable;
import org.springframework.util.ObjectUtils;

public class SecurityContextImpl implements SecurityContext {

    private @Nullable Authentication authentication;

    public SecurityContextImpl() {
    }

    public SecurityContextImpl(@Nullable Authentication authentication) {
        this.authentication = authentication;
    }

    @Override
    public @Nullable Authentication getAuthentication() {
        return this.authentication;
    }

    @Override
    public void setAuthentication(@Nullable Authentication authentication) {
        this.authentication = authentication;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof SecurityContextImpl that &&
                ObjectUtils.nullSafeEquals(this.authentication, that.authentication));
    }

    @Override
    public int hashCode() {
        return ObjectUtils.nullSafeHashCode(authentication);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName()).append(" [");
        if (this.authentication == null) {
            sb.append("Null authentication");
        }
        else {
            sb.append("Authentication=").append(this.authentication);
        }
        sb.append("]");
        return sb.toString();
    }
}

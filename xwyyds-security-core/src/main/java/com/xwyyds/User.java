package com.xwyyds;

import org.jspecify.annotations.Nullable;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

public class User implements UserDetails{

    @Override
    public Long getId() {
        return null;
    }

    @Override
    public String getUsername() {
        return "";
    }

    @Override
    public @Nullable String getPassword() {
        return "";
    }

    @Override
    public Collection<GrantedPermission> getPermissions() {
        return List.of();
    }
}

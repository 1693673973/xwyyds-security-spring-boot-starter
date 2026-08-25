package com.xwyyds;

import com.xwyyds.exception.AuthenticationException;
import org.jspecify.annotations.Nullable;
import java.util.Map;

public class ProviderManager implements AuthenticationManager {

    private final Map<Class<? extends Authentication>, AuthenticationProvider> providerMapping;

    private @Nullable AuthenticationManager parent;

    public ProviderManager(Map<Class<? extends Authentication>, AuthenticationProvider> providerMapping) {
        this(providerMapping, null);
    }

    public ProviderManager(Map<Class<? extends Authentication>, AuthenticationProvider> providerMapping, @Nullable AuthenticationManager parent) {
        this.providerMapping = providerMapping;
        this.parent = parent;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        return providerMapping.get(authentication.getClass()).authenticate(authentication);
    }

}

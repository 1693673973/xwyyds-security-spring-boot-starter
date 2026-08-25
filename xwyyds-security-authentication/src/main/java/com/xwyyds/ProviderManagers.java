package com.xwyyds;

import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

public class ProviderManagers implements AuthenticationManagers {

    private final Map<Class<? extends Authentication>, AuthenticationManager> providerManagerMapping = new HashMap<>(8);

    @Override
    public @Nullable <T extends Authentication> AuthenticationManager getAuthenticationManager(Class<T> authenticationType) {
        return this.providerManagerMapping.get(authenticationType);
    }

    @SafeVarargs
    public final void registerProviderManager(AuthenticationManager authenticationManager, Class<? extends Authentication>... authenticationTypes) {
        Assert.notNull(authenticationManager, "authenticationManager must not be null");
        Assert.notEmpty(authenticationTypes, "authenticationTypes must not be empty");
        for (Class<? extends Authentication> authenticationType : authenticationTypes) {
            providerManagerMapping.put(authenticationType, authenticationManager);
        }
    }
}

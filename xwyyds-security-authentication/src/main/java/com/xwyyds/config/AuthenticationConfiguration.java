package com.xwyyds.config;

import com.xwyyds.AuthenticationManager;
import com.xwyyds.AuthenticationManagers;
import com.xwyyds.ProviderManagers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public class AuthenticationConfiguration {

    public AuthenticationManagers authenticationManagers(){
        return new ProviderManagers();
    }

}

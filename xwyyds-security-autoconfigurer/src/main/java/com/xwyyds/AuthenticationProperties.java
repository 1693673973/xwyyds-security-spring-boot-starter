package com.xwyyds;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "xwyyds.security.authentication")
public class AuthenticationProperties {

}

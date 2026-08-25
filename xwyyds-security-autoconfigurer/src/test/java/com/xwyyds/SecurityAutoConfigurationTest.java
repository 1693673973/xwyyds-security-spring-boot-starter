package com.xwyyds;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;


public class SecurityAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withPropertyValues("xwyyds.security.enabled=true", "xwyyds.security.name=xwyyds")
            .withConfiguration(AutoConfigurations.of(SecurityAutoConfiguration.class));


    @Test
    void testAutoConfiguration() {
        this.contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AuthenticationService.class);
            AuthenticationService authenticationService = context.getBean(AuthenticationService.class);
            assertThat(context).getBean("authenticationService").isSameAs(authenticationService);
            System.out.println(authenticationService.name());
        });
    }
}

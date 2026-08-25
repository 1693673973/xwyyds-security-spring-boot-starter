package com.xwyyds.support;

import com.xwyyds.*;
import com.xwyyds.encoder.PasswordEncoder;
import com.xwyyds.encoder.SimplePasswordEncoder;
import com.xwyyds.exception.AuthenticationException;
import com.xwyyds.exception.BadCredentialsException;
import org.springframework.util.Assert;

import java.util.Collection;

public class UsernamePasswordAuthenticationProvider extends AbstractUserDetailsAuthenticationProvider {

    private final UserDetailsService userDetailsService;

    private final PasswordEncoder passwordEncoder = new SimplePasswordEncoder();

    public UsernamePasswordAuthenticationProvider(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected Authentication createSuccesseAuthentication(UserDetails userDetails, Authentication authentication) {
        Collection<GrantedPermission> permissions = userDetails.getPermissions();
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(authentication.getPrincipal(), null, permissions);
        usernamePasswordAuthenticationToken.setDetails(authentication.getDetails());
        return usernamePasswordAuthenticationToken;
    }

    @Override
    protected UserDetails retriveUserDetails(String userIdentify) {
        return userDetailsService.loadUserDetails(userIdentify);
    }

    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails, Authentication authentication) throws AuthenticationException {
        String encodedPassword = userDetails.getPassword();
        String rowPassword = (String) authentication.getCredentials();
        if (!passwordEncoder.matches(rowPassword, encodedPassword)) {
            throw new BadCredentialsException("");
        }
    }

    @Override
    protected void doAfterPropertiesSet() {
        Assert.notNull(userDetailsService, "userDetailsService must not be null");
    }
}

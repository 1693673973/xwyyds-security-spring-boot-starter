package com.xwyyds.support;

import com.xwyyds.*;
import com.xwyyds.VerificationCodeChecker;
import com.xwyyds.exception.AuthenticationException;
import org.springframework.util.Assert;

import java.util.Collection;

public class SMSAuthenticationProvider extends AbstractUserDetailsAuthenticationProvider {

    private final UserDetailsService userDetailsService;

    private final VerificationCodeChecker verificationCodeChecker;

    public SMSAuthenticationProvider(UserDetailsService userDetailsService, VerificationCodeChecker verificationCodeChecker) {
        Assert.notNull(userDetailsService, "userDetailsService must not be null");
        Assert.notNull(verificationCodeChecker, "verificationCodeChecker must not be null");
        this.userDetailsService = userDetailsService;
        this.verificationCodeChecker = verificationCodeChecker;
    }

    @Override
    protected Authentication createSuccesseAuthentication(UserDetails userDetails, Authentication authentication) {
        Collection<GrantedPermission> permissions = userDetails.getPermissions();
        SMSAuthenticationToken smsAuthenticationToken = new SMSAuthenticationToken(authentication.getPrincipal(), null, permissions);
        smsAuthenticationToken.setDetails(authentication.getDetails());
        return smsAuthenticationToken;
    }

    @Override
    protected UserDetails retriveUserDetails(String userIdentify) {
        return userDetailsService.loadUserDetails(userIdentify);
    }

    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails, Authentication authentication) throws AuthenticationException {
        String target = (String) authentication.getPrincipal();
        String verificationCode = (String) authentication.getCredentials();
        verificationCodeChecker.check(target,verificationCode);
    }

    @Override
    protected void doAfterPropertiesSet() {
        Assert.notNull(userDetailsService, "userDetailsService must not be null");
        Assert.notNull(verificationCodeChecker, "verificationCodeChecker must not be null");
    }

}

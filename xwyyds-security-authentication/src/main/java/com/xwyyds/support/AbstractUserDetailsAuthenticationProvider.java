package com.xwyyds.support;

import com.xwyyds.*;
import com.xwyyds.exception.CredentialsExpiredException;
import com.xwyyds.exception.AuthenticationException;
import com.xwyyds.exception.DisabledException;
import com.xwyyds.exception.LockedException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;


/**
 * 所有需要获取{@code UserDetails}的{@code AuthenticationProvider}的基类
 */
public abstract class AbstractUserDetailsAuthenticationProvider implements AuthenticationProvider, InitializingBean {

    private UserDetailsCache userCache;

    private final UserDetailsChecker preAuthenticationChecks = new DefaultPreAuthenticationChecks();

    private final UserDetailsChecker postAuthenticationChecks = new DefaultPostAuthenticationChecks();

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        String userIdentify = determineUserIdentify(authentication);

        UserDetails userDetails = null;

        userDetails = userCache.getByIdentity(userIdentify);

        if (userDetails == null) {
            userDetails = retriveUserDetails(userIdentify);
            //认证前检查：账号是否禁用，锁定等等
            preAuthenticationChecks.check(userDetails);
            //认证检查
            additionalAuthenticationChecks(userDetails, authentication);
            //认证后检查：
            postAuthenticationChecks.check(userDetails);

            this.userCache.put(userDetails);
        }

        return createSuccesseAuthentication(userDetails, authentication);
    }

    protected abstract Authentication createSuccesseAuthentication(UserDetails userDetails, Authentication authentication);

    /**
     * 确认认证主体的标识符，尚未执行认证前，通常是{@code Principle}，标识符可能是username,phone,email等
     */
    private String determineUserIdentify(Authentication authentication) {
        String userIdentify = (String) authentication.getPrincipal();
        if (userIdentify == null) {
            throw new IllegalStateException();
        }
        return userIdentify;
    }

    protected abstract UserDetails retriveUserDetails(String userIdentify);

    protected abstract void additionalAuthenticationChecks(UserDetails userDetails, Authentication authentication) throws AuthenticationException;

    public UserDetailsCache getUserCache() {
        return userCache;
    }

    public void setUserCache(UserDetailsCache userCache) {
        this.userCache = userCache;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(userCache, "userCache must not be null");
        doAfterPropertiesSet();
    }

    //子类可以重写该方法，对属性进行额外的检查
    protected void doAfterPropertiesSet() {
    }

    private static final class DefaultPreAuthenticationChecks implements UserDetailsChecker {

        @Override
        public void check(UserDetails userDetails) {
            if (!userDetails.isEnabled()) {
                throw new DisabledException("Account is disabled!");
            }

            if (!userDetails.isAccountNonLocked()) {
                throw new LockedException("Account is locked!");
            }
        }
    }

    private static final class DefaultPostAuthenticationChecks implements UserDetailsChecker {

        @Override
        public void check(UserDetails userDetails) {
            if (!userDetails.isCredentialsNonExpired()) {
                throw new CredentialsExpiredException("Credentials has expired!");
            }
        }
    }

}

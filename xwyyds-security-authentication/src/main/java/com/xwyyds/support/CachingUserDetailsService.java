package com.xwyyds.support;

import com.xwyyds.UserDetails;
import com.xwyyds.UserDetailsCache;
import com.xwyyds.UserDetailsService;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.List;

/**
 * 由于UserDetailsService和UserDetailsCache可能有多种组合的实现类，为了避免类爆炸，通过装饰器模式实现
 */
public class CachingUserDetailsService implements UserDetailsService {

    private final UserDetailsService delegate;

    private final UserDetailsCache cache;

    public CachingUserDetailsService(UserDetailsService delegate,  UserDetailsCache cache) {
        Assert.notNull(delegate, "delegate must not be null");
        Assert.notNull(cache, "cache must not be null");
        this.delegate = delegate;
        this.cache = cache;
    }

    @Override
    public @Nullable UserDetails loadUserDetails(String identify) {
        UserDetails userDetails = this.cache.getByIdentity(identify);
        if (userDetails == null) {
            userDetails = this.delegate.loadUserDetails(identify);
            if (userDetails != null) {
                this.cache.put(userDetails);
            }
        }

        return userDetails;
    }

}

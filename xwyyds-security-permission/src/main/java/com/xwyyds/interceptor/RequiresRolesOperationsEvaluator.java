
package com.xwyyds.interceptor;

import com.xwyyds.Authentication;
import com.xwyyds.UserDetails;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.Collection;
import java.util.Arrays;

public class RequiresRolesOperationsEvaluator {

    private final UserRolesProvider userRolesProvider;

    public RequiresRolesOperationsEvaluator(UserRolesProvider userRolesProvider) {
        Assert.notNull(userRolesProvider, "userRolesProvider must not be null!");
        this.userRolesProvider = userRolesProvider;
    }

    public boolean hasRole(Authentication authentication, String role) {
        if (authentication.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Collection<String> roles = userRolesProvider.getRoles(userDetails.getId());
            return roles.contains(role);
        }
        return false;
    }

    public boolean hasAnyRoles(Authentication authentication, String... roles) {
        if (authentication.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Collection<String> userRoles = userRolesProvider.getRoles(userDetails.getId());
            return Arrays.stream(roles).anyMatch(userRoles::contains);
        }
        return false;
    }

    public boolean hasAllRoles(Authentication authentication, String... roles) {
        if (authentication.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Collection<String> userRoles = userRolesProvider.getRoles(userDetails.getId());
            return Arrays.stream(roles).allMatch(userRoles::contains);
        }
        return false;
    }

    @FunctionalInterface
    public interface UserRolesProvider {

        Collection<String> getRoles(Serializable userId);

    }
}

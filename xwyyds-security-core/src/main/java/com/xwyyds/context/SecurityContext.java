package com.xwyyds.context;

import com.xwyyds.Authentication;
import org.jspecify.annotations.Nullable;

import java.io.Serializable;


public interface SecurityContext extends Serializable {

    @Nullable Authentication getAuthentication();

    void setAuthentication(@Nullable Authentication authentication);
}

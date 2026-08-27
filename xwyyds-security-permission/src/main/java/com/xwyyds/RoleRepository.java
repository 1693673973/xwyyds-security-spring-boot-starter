package com.xwyyds;


import java.util.Set;

public interface RoleRepository {

    boolean contains(long userId, Set<String> roleNames);

}

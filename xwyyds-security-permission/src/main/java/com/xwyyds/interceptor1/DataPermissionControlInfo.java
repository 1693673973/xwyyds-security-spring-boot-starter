package com.xwyyds.interceptor1;

import com.xwyyds.annotation1.DataPermissionControl;
import org.springframework.util.Assert;

public record DataPermissionControlInfo(String resource, String action,
                                        DataPermissionControl.Mode mode) {
    public DataPermissionControlInfo {
        Assert.notNull(resource, "resource must not be null!");
        Assert.notNull(action, "action must not be null!");
    }

    public DataPermissionControlInfo merge(DataPermissionControlInfo parent) {
        String resource = this.resource.isEmpty() ? parent.resource() : this.resource;
        String action = this.action.isEmpty() ? parent.action() : this.action;
        DataPermissionControl.Mode mode = this.mode != parent.mode ? parent.mode : this.mode;//TODO 有问题
        return new DataPermissionControlInfo(resource, action, mode);
    }

    public boolean isIncomplete() {
        return this.resource.isEmpty() || this.action.isEmpty() || this.mode == null;
    }
}

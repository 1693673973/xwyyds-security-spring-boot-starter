package com.xwyyds.annotation;

import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.AdviceMode;
import org.springframework.context.annotation.AdviceModeImportSelector;
import org.springframework.context.annotation.AutoProxyRegistrar;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class PermissionControlConfigurationSelector extends AdviceModeImportSelector<EnablePermissionControl> {

    @Override
    protected String @Nullable [] selectImports(AdviceMode adviceMode) {
        return switch (adviceMode) {
            case PROXY -> getProxyImports();
            case ASPECTJ -> throw new UnsupportedOperationException();
        };
    }

    private String[] getProxyImports() {
        List<String> result = new ArrayList<>(3);
        result.add(AutoProxyRegistrar.class.getName());
        result.add(ProxyPermissionControlConfiguration.class.getName());
        return StringUtils.toStringArray(result);
    }

}

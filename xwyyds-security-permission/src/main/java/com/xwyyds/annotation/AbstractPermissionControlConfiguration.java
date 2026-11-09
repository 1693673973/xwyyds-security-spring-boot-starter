package com.xwyyds.annotation;

import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportAware;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;

@Configuration(proxyBeanMethods = false)
public abstract class AbstractPermissionControlConfiguration implements ImportAware {

    protected @Nullable AnnotationAttributes enablePermissionControl;

    @Override
    public void setImportMetadata(AnnotationMetadata importMetadata) {
        this.enablePermissionControl = AnnotationAttributes.fromMap(
                importMetadata.getAnnotationAttributes(EnablePermissionControl.class.getName()));
        if (this.enablePermissionControl == null) {
            throw new IllegalArgumentException(
                    "@EnablePermissionControl is not present on importing class " + importMetadata.getClassName());
        }
    }
}

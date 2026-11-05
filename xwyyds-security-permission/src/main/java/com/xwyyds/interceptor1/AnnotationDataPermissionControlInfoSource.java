package com.xwyyds.interceptor1;

import com.xwyyds.annotation1.DataPermissionControlAnnotationParser;
import com.xwyyds.annotation1.SpringDataPermissionControlAnnotationParser;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.AnnotatedElement;

public class AnnotationDataPermissionControlInfoSource extends AbstractFallbackDataPermissionControlInfoSource {

    private final DataPermissionControlAnnotationParser annotationParser;

    private boolean publicMethodsOnly = true;

    public AnnotationDataPermissionControlInfoSource() {
        this.annotationParser = new SpringDataPermissionControlAnnotationParser();
    }

    public AnnotationDataPermissionControlInfoSource(boolean publicMethodsOnly) {
        this();
        this.publicMethodsOnly = publicMethodsOnly;
    }

    public AnnotationDataPermissionControlInfoSource(DataPermissionControlAnnotationParser annotationParser) {
        Assert.notNull(annotationParser, "DataPermissionControlAnnotationParser must not be null!");
        this.annotationParser = annotationParser;
    }

    public void setPublicMethodsOnly(boolean publicMethodsOnly) {
        this.publicMethodsOnly = publicMethodsOnly;
    }

    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return this.annotationParser.isCandidateClass(targetClass);
    }

    @Override
    protected DataPermissionControlInfo findDataPermissionControlInfo(AnnotatedElement element) {
        return this.annotationParser.parseDataPermissionControlInfo(element);
    }

    @Override
    protected boolean allowPublicMethodsOnly() {
        return this.publicMethodsOnly;
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof AnnotationDataPermissionControlInfoSource that &&
                this.annotationParser.equals(that.annotationParser) &&
                this.publicMethodsOnly == that.publicMethodsOnly);
    }

    @Override
    public int hashCode() {
        return this.annotationParser.hashCode() * 31 + Boolean.hashCode(this.publicMethodsOnly);
    }
}

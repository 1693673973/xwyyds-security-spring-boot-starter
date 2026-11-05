package com.xwyyds.interceptor;

import com.xwyyds.annotation.PermissionAnnotationParser;
import com.xwyyds.annotation.SpringPermissionAnnotationParser;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.Method;
import java.util.*;

public class AnnotationPermissionControlAttributeSource extends AbstractPermissionControlAttributeSource {

    private final Set<PermissionAnnotationParser> annotationParsers;

    private boolean publicMethodsOnly = true;

    public AnnotationPermissionControlAttributeSource() {
        this.annotationParsers = Collections.singleton(new SpringPermissionAnnotationParser());
    }

    public AnnotationPermissionControlAttributeSource(boolean publicMethodsOnly) {
        this();
        this.publicMethodsOnly = publicMethodsOnly;
    }

    public AnnotationPermissionControlAttributeSource(PermissionAnnotationParser annotationParser) {
        Assert.notNull(annotationParser, "PermissionAnnotationParser must not be null!");
        this.annotationParsers = Collections.singleton(annotationParser);
    }

    public AnnotationPermissionControlAttributeSource(PermissionAnnotationParser... annotationParsers) {
        Assert.notEmpty(annotationParsers, "At least one PermissionAnnotationParser needs to be specified!");
        this.annotationParsers = Set.of(annotationParsers);
    }

    public AnnotationPermissionControlAttributeSource(Set<PermissionAnnotationParser> annotationParsers) {
        Assert.notEmpty(annotationParsers, "At least one PermissionAnnotationParser needs to be specified!");
        this.annotationParsers = annotationParsers;
    }

    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        for (PermissionAnnotationParser parser : this.annotationParsers) {
            if (parser.isCandidateClass(targetClass)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected @Nullable Collection<PermissionControlAttribute> findPermissionControlAttributes(Class<?> targetClass) {
        return determinePermissionControlAttributes(parser -> parser.parsePermissionAnnotations(targetClass));
    }

    @Override
    protected @Nullable Collection<PermissionControlAttribute> findPermissionControlAttributes(Method method) {
        return determinePermissionControlAttributes(parser -> parser.parsePermissionAnnotations(method));
    }

    private @Nullable Collection<PermissionControlAttribute> determinePermissionControlAttributes(PermissionControlAttributeProvider provider) {
        Collection<PermissionControlAttribute> attrs = null;
        for (PermissionAnnotationParser parser : this.annotationParsers) {
            Collection<PermissionControlAttribute> annoAttrs = provider.getPermissionControlAttribute(parser);
            if (annoAttrs != null) {
                if (attrs == null) {
                    attrs = annoAttrs;
                }
                else {
                    Collection<PermissionControlAttribute> combined = new ArrayList<>(attrs.size() + annoAttrs.size());
                    combined.addAll(attrs);
                    combined.addAll(annoAttrs);
                    attrs = combined;
                }
            }
        }
        return attrs;
    }

    @Override
    protected boolean allowPublicMethodsOnly() {
        return this.publicMethodsOnly;
    }


    @Override
    public boolean equals(@Nullable Object other) {
        return this == other || (other instanceof AnnotationPermissionControlAttributeSource that &&
                this.annotationParsers.equals(that.annotationParsers) &&
                this.publicMethodsOnly == that.publicMethodsOnly);
    }

    @Override
    public int hashCode() {
        return this.annotationParsers.hashCode();
    }

    @FunctionalInterface
    private interface PermissionControlAttributeProvider {
        Collection<PermissionControlAttribute> getPermissionControlAttribute(PermissionAnnotationParser parser);
    }
}

package com.xwyyds.interceptor;

import com.xwyyds.annotation.AccessControlAnnotationParser;
import com.xwyyds.annotation.SpringAccessControlAnnotationParser;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.*;

public class AnnotationAccessControlAttributeSource extends AbstractFallbackAccessControlAttributeSource {

    private final Set<AccessControlAnnotationParser> annotationParsers;

    private boolean publicMethodsOnly = true;

    public AnnotationAccessControlAttributeSource() {
        this.annotationParsers = Collections.singleton(new SpringAccessControlAnnotationParser());
    }

    public AnnotationAccessControlAttributeSource(boolean publicMethodsOnly) {
        this();
        this.publicMethodsOnly = publicMethodsOnly;
    }

    public AnnotationAccessControlAttributeSource(AccessControlAnnotationParser annotationParser) {
        Assert.notNull(annotationParser, "AccessControlAnnotationParser must not be null");
        this.annotationParsers = Collections.singleton(annotationParser);
    }

    public AnnotationAccessControlAttributeSource(AccessControlAnnotationParser... annotationParsers) {
        Assert.notNull(annotationParsers, "At least one AccessControlAnnotationParser needs to be specified");
        this.annotationParsers = Set.of(annotationParsers);
    }

    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        for (AccessControlAnnotationParser parser : this.annotationParsers) {
            if (parser.isCandidateClass(targetClass)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected @Nullable Collection<AccessControlAttribute> findAccessControlAttributes(Class<?> clazz) {
        return determineAccessControlAttributes(clazz);
    }

    @Override
    protected @Nullable Collection<AccessControlAttribute> findAccessControlAttributes(Method method) {
        return determineAccessControlAttributes(method);
    }

    protected @Nullable Collection<AccessControlAttribute> determineAccessControlAttributes(AnnotatedElement element) {
        Collection<AccessControlAttribute> acAttrs = null;
        for (AccessControlAnnotationParser parser : this.annotationParsers) {
            Collection<AccessControlAttribute> attributes = parser.parseAccessControlAnnotations(element);
            if (attributes != null) {
                if (acAttrs == null) {
                    acAttrs = attributes;
                }
                else {
                    Collection<AccessControlAttribute> combined = new ArrayList<>(acAttrs.size() + attributes.size());
                    combined.addAll(acAttrs);
                    combined.addAll(attributes);
                    acAttrs = combined;
                }
            }
        }
        return acAttrs;
    }

    @Override
    protected boolean allowPublicMethodsOnly() {
        return this.publicMethodsOnly;
    }
}

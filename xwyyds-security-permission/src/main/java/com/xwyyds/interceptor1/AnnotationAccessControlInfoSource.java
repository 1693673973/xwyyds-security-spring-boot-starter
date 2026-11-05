package com.xwyyds.interceptor1;

import com.xwyyds.annotation1.AccessControlAnnotationParser;
import com.xwyyds.annotation1.SpringAccessControlAnnotationParser;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.*;

public class AnnotationAccessControlInfoSource extends AbstractFallbackAccessControlInfoSource {

    private final Set<AccessControlAnnotationParser> annotationParsers;

    private boolean publicMethodsOnly = true;

    public AnnotationAccessControlInfoSource() {
        this.annotationParsers = Collections.singleton(new SpringAccessControlAnnotationParser());
    }

    public AnnotationAccessControlInfoSource(boolean publicMethodsOnly) {
        this();
        this.publicMethodsOnly = publicMethodsOnly;
    }

    public AnnotationAccessControlInfoSource(AccessControlAnnotationParser annotationParser) {
        Assert.notNull(annotationParser, "AccessControlAnnotationParser must not be null");
        this.annotationParsers = Collections.singleton(annotationParser);
    }

    public AnnotationAccessControlInfoSource(AccessControlAnnotationParser... annotationParsers) {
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
    protected @Nullable Collection<AccessControlInfo> findAccessControlInfos(Class<?> clazz) {
        return determineAccessControlInfos(clazz);
    }

    @Override
    protected @Nullable Collection<AccessControlInfo> findAccessControlInfos(Method method) {
        return determineAccessControlInfos(method);
    }

    protected @Nullable Collection<AccessControlInfo> determineAccessControlInfos(AnnotatedElement element) {
        Collection<AccessControlInfo> acInfos = null;
        for (AccessControlAnnotationParser parser : this.annotationParsers) {
            Collection<AccessControlInfo> infos = parser.parseAccessControlInfos(element);
            if (infos != null) {
                if (acInfos == null) {
                    acInfos = infos;
                }
                else {
                    Collection<AccessControlInfo> combined = new ArrayList<>(acInfos.size() + infos.size());
                    combined.addAll(acInfos);
                    combined.addAll(infos);
                    acInfos = combined;
                }
            }
        }
        return acInfos;
    }

    @Override
    protected boolean allowPublicMethodsOnly() {
        return this.publicMethodsOnly;
    }
}

package com.xwyyds.annotation;

import com.xwyyds.interceptor.*;
import org.jspecify.annotations.Nullable;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.*;

public class SpringPermissionAnnotationParser implements PermissionAnnotationParser {

    private static final Set<Class<? extends Annotation>> PERMISSION_CONTROL_ANNOTATIONS = Set.of(
            AccessControl.class, DataPermissionControl.class,
            RequiresRoles.class, RequiresPermissions.class,
            RequiresRead.class, RequiresWrite.class
    );

    private final Set<ConditionParser> conditionParsers;

    public SpringPermissionAnnotationParser() {
        this.conditionParsers = Set.of(
                new RequiresRolesConditionParser(),
                new RequiresPermissionsConditionParser(),
                new RequiresReadConditionParser(),
                new RequiresWriteConditionParser()
        );
    }

    public SpringPermissionAnnotationParser(Set<ConditionParser> conditionParsers) {
        Assert.notNull(conditionParsers, "conditionParsers must be not null!");
        this.conditionParsers = conditionParsers;
    }

    public SpringPermissionAnnotationParser(ConditionParser... conditionParsers) {
        Assert.notNull(conditionParsers, "conditionParsers must be not null!");
        this.conditionParsers = Set.of(conditionParsers);
    }


    @Override
    public boolean isCandidateClass(Class<?> targetClass) {
        return AnnotationUtils.isCandidateClass(targetClass, PERMISSION_CONTROL_ANNOTATIONS);
    }

    @Override
    public @Nullable Collection<PermissionControlAttribute> parsePermissionAnnotations(AnnotatedElement ae) {
        Collection<PermissionControlAttribute> attrs = parsePermissionAnnotations(ae, false);
        if (attrs != null && attrs.size() > 1) {
            Collection<PermissionControlAttribute> localAttrs = parsePermissionAnnotations(ae, true);
            if (localAttrs != null) {
                return localAttrs;
            }
        }
        return attrs;
    }

    private @Nullable Collection<PermissionControlAttribute> parsePermissionAnnotations(AnnotatedElement ae, boolean localOnly) {
        Collection<? extends Annotation> annotations = localOnly ?
                AnnotatedElementUtils.getAllMergedAnnotations(ae, PERMISSION_CONTROL_ANNOTATIONS) :
                AnnotatedElementUtils.findAllMergedAnnotations(ae, PERMISSION_CONTROL_ANNOTATIONS);
        if (annotations.isEmpty()) {
            return null;
        }

        Collection<PermissionControlAttribute> attrs = new ArrayList<>(1);
        annotations.stream().filter(AccessControl.class::isInstance).map(AccessControl.class::cast).forEach(
                accessControl -> attrs.add(parseAccessControlAnnotation(ae, accessControl)));
        annotations.stream().filter(DataPermissionControl.class::isInstance).map(DataPermissionControl.class::cast).forEach(
                dataPermissionControl -> attrs.add(parseDataPermissionControlAnnotation(ae, dataPermissionControl)));
        annotations.stream().filter(RequiresRoles.class::isInstance).map(RequiresRoles.class::cast).forEach(
                requiresRoles -> attrs.add(parseRequiresRolesAnnotation(ae, requiresRoles)));
        annotations.stream().filter(RequiresPermissions.class::isInstance).map(RequiresPermissions.class::cast).forEach(
                requiresPermissions -> attrs.add(parseRequiresPermissionsAnnotation(ae, requiresPermissions)));
        annotations.stream().filter(RequiresRead.class::isInstance).map(RequiresRead.class::cast).forEach(
                requiresRead -> attrs.add(parseRequiresReadAnnotation(ae, requiresRead)));
        annotations.stream().filter(RequiresWrite.class::isInstance).map(RequiresWrite.class::cast).forEach(
                requiresWrite -> attrs.add(parseRequiresWriteAnnotation(ae, requiresWrite)));

        return attrs;
    }

    private AccessControlAttribute parseAccessControlAnnotation(AnnotatedElement ae, AccessControl accessControl) {
        AccessControlAttribute.Builder builder = new AccessControlAttribute.Builder();
        builder.setName(ae.toString());
        builder.setCondition(accessControl.condition());
        return builder.build();
    }

    private DataPermissionControlAttribute parseDataPermissionControlAnnotation(AnnotatedElement ae, DataPermissionControl dataPermissionControl) {
        DataPermissionControlAttribute.Builder builder = new DataPermissionControlAttribute.Builder();
        builder.setName(ae.toString());
        builder.setResource(dataPermissionControl.resource());
        builder.setActions(dataPermissionControl.actions());
        builder.setCondition(dataPermissionControl.condition());
        return builder.build();
    }

    private RequiresRolesAttribute parseRequiresRolesAnnotation(AnnotatedElement ae, RequiresRoles requiresRoles) {
        RequiresRolesAttribute.Builder builder = new RequiresRolesAttribute.Builder();
        builder.setName(ae.toString());
        builder.setCondition(getRequiresRolesCondition(ae, requiresRoles));
        return builder.build();
    }

    private String getRequiresRolesCondition(AnnotatedElement ae, RequiresRoles requiresRoles) {
        validateRequiresRolesAttribute(ae, requiresRoles);
        ConditionParser<RequiresRoles> conditionParser = getConditionParser(RequiresRoles.class);
        return conditionParser.parse(requiresRoles);
    }

    private <T extends Annotation> ConditionParser<T> getConditionParser(Class<? extends T> pcAnno) {
        return this.conditionParsers.stream()
                .filter(conditionParser -> conditionParser.annotationType().equals(pcAnno))
                .findFirst()
                .get();
    }

    private void validateRequiresRolesAttribute(AnnotatedElement ae, RequiresRoles requiresRoles) {

        int configuredCount = 0;
        if (StringUtils.hasText(requiresRoles.hasRole())) {
            configuredCount++;
        }
        if (requiresRoles.any().length > 0) {
            configuredCount++;
        }
        if (requiresRoles.all().length > 0) {
            configuredCount++;
        }

        if (configuredCount > 1) {
            throw new IllegalStateException(
                    "Invalid @RequiresRoles configuration on '" + ae + "'. " +
                            "Attributes 'hasRole' (or 'value'), 'any' and 'all' are mutually exclusive. " +
                            "Only one of them may be configured.");
        }

        if (configuredCount == 0) {
            throw new IllegalStateException(
                    "Invalid @RequiresRoles configuration on '" + ae + "'. " +
                            "One of 'hasRole' (or 'value'), 'any' or 'all' must be specified.");
        }
    }

    private RequiresPermissionsAttribute parseRequiresPermissionsAnnotation(AnnotatedElement ae, RequiresPermissions requiresPermissions) {
        RequiresPermissionsAttribute.Builder builder = new RequiresPermissionsAttribute.Builder();
        builder.setName(ae.toString());
        builder.setCondition(getRequiresPermissionsCondition(ae, requiresPermissions));
        return builder.build();
    }

    private String getRequiresPermissionsCondition(AnnotatedElement ae, RequiresPermissions requiresPermissions) {
        validateRequiresPermissions(ae, requiresPermissions);
        ConditionParser<RequiresPermissions> conditionParser = getConditionParser(RequiresPermissions.class);
        return conditionParser.parse(requiresPermissions);
    }

    private void validateRequiresPermissions(AnnotatedElement ae, RequiresPermissions requiresPermissions) {
        int configuredCount = 0;
        if (StringUtils.hasText(requiresPermissions.hasPermission())) {
            configuredCount++;
        }
        if (requiresPermissions.any().length > 0) {
            configuredCount++;
        }
        if (requiresPermissions.all().length > 0) {
            configuredCount++;
        }

        if (configuredCount > 1) {
            throw new IllegalStateException(
                    "Invalid @requiresPermissions configuration on '" + ae + "'. " +
                            "Attributes 'hasPermission' (or 'value'), 'any' and 'all' are mutually exclusive. " +
                            "Only one of them may be configured.");
        }

        if (configuredCount == 0) {
            throw new IllegalStateException(
                    "Invalid @requiresPermissions configuration on '" + ae + "'. " +
                            "One of 'hasPermission' (or 'value'), 'any' or 'all' must be specified.");
        }
    }

    private RequiresReadAttribute parseRequiresReadAnnotation(AnnotatedElement ae, RequiresRead requiresRead) {
        RequiresReadAttribute.Builder builder = new RequiresReadAttribute.Builder();
        builder.setName(ae.toString());
        builder.setCondition(getRequiresReadCondition(ae, requiresRead));
        return builder.build();
    }

    private String getRequiresReadCondition(AnnotatedElement ae, RequiresRead requiresRead) {
        ConditionParser<RequiresRead> conditionParser = getConditionParser(RequiresRead.class);
        return conditionParser.parse(requiresRead);
    }

    private RequiresWriteAttribute parseRequiresWriteAnnotation(AnnotatedElement ae, RequiresWrite requiresWrite) {
        RequiresWriteAttribute.Builder builder = new RequiresWriteAttribute.Builder();
        builder.setName(ae.toString());
        builder.setCondition(getRequiresWriteCondition(ae, requiresWrite));
        return builder.build();
    }

    private String getRequiresWriteCondition(AnnotatedElement ae, RequiresWrite requiresWrite) {
        ConditionParser<RequiresWrite> conditionParser = getConditionParser(RequiresWrite.class);
        return conditionParser.parse(requiresWrite);
    }

    interface ConditionParser<T extends Annotation> {

        String parse(T annotation);

        Class<T> annotationType();
    }

    private static class RequiresRolesConditionParser implements ConditionParser<RequiresRoles> {

        private static final String HAS_ROLE_CONDITION_PREFIX = "hasRole";
        private static final String HAS_ANY_ROLES_CONDITION_PREFIX = "hasAnyRoles";
        private static final String HAS_ALL_ROLES_CONDITION_PREFIX = "hasAllRoles";

        @Override
        public String parse(RequiresRoles requiresRoles) {
            String role = requiresRoles.hasRole();
            if (!role.isEmpty()) {
                return HAS_ROLE_CONDITION_PREFIX + "('" + role + "')";
            }

            String[] any = requiresRoles.any();
            if (any.length > 0) {
                String args = String.join("','", any);
                return HAS_ANY_ROLES_CONDITION_PREFIX + "('" + args + "')";
            }

            String[] all = requiresRoles.all();
            if (all.length > 0) {
                String args = String.join(",", all);
                return HAS_ALL_ROLES_CONDITION_PREFIX + "('" + args + "')";
            }
            throw new IllegalArgumentException();
        }

        @Override
        public Class<RequiresRoles> annotationType() {
            return RequiresRoles.class;
        }
    }

    private static class RequiresPermissionsConditionParser implements ConditionParser<RequiresPermissions> {

        private static final String HAS_PERMISSION_CONDITION_PREFIX = "hasPermission";
        private static final String HAS_ANY_PERMISSION_CONDITION_PREFIX = "hasAnyPermissions";
        private static final String HAS_ALL_PERMISSION_CONDITION_PREFIX = "hasAllPermissions";


        @Override
        public String parse(RequiresPermissions requiresPermissions) {
            String permission = requiresPermissions.hasPermission();
            if (!permission.isEmpty()) {
                return HAS_PERMISSION_CONDITION_PREFIX + "('" + permission + "')";
            }

            String[] any = requiresPermissions.any();
            if (any.length > 0) {
                return HAS_ANY_PERMISSION_CONDITION_PREFIX + "('" + String.join("','", any) + "')";
            }
            String[] all = requiresPermissions.all();
            if (all.length > 0) {
                return HAS_ALL_PERMISSION_CONDITION_PREFIX + "('" + String.join("','", all) + "')";
            }
            throw new IllegalArgumentException();
        }

        @Override
        public Class<RequiresPermissions> annotationType() {
            return RequiresPermissions.class;
        }
    }

    private static class RequiresReadConditionParser implements ConditionParser<RequiresRead> {

        @Override
        public String parse(RequiresRead requiresRead) {
            return RequiresPermissionsConditionParser.HAS_PERMISSION_CONDITION_PREFIX + "('" + requiresRead.resource() + ":read')";
        }

        @Override
        public Class<RequiresRead> annotationType() {
            return RequiresRead.class;
        }
    }

    private static class RequiresWriteConditionParser implements ConditionParser<RequiresWrite> {

        @Override
        public String parse(RequiresWrite requiresWrite) {
            return RequiresPermissionsConditionParser.HAS_PERMISSION_CONDITION_PREFIX + "('" + requiresWrite.resource() + ":write')";
        }

        @Override
        public Class<RequiresWrite> annotationType() {
            return RequiresWrite.class;
        }
    }
}


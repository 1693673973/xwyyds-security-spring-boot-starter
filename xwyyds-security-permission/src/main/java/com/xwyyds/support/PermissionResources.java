package com.xwyyds.support;

import com.xwyyds.PermissionResource;
import com.xwyyds.ResourceType;

public abstract class PermissionResources {

    public static final PermissionResource ANY = new GenericPermissionResource("*", ResourceType.ANY, "*");

    private PermissionResources() {
    }

    public static PermissionResource ofAPI(String resourceName, String apiPath) {
        return of(resourceName, ResourceType.API, apiPath);
    }

    public static PermissionResource ofData(String resourceName, String dataPath) {
        return of(resourceName, ResourceType.DATA, dataPath);
    }

    public static PermissionResource ofDatabaseTable(String resourceName, String tableName) {
        return of(resourceName, ResourceType.DATABASE_TABLE, tableName);
    }

    public static PermissionResource ofDatabaseRecord(String resourceName, String tableName, String recordId) {
        return of(resourceName, ResourceType.DATABASE_RECORD, tableName + "." + recordId);
    }

    public static PermissionResource ofDatabaseField(String resourceName, String tableName, String fieldName) {
        return of(resourceName, ResourceType.DATABASE_FIELD, tableName + "." + fieldName);
    }

    public static PermissionResource of(String resourceName, ResourceType resourceType, String resourceSource) {
        return new GenericPermissionResource(resourceName, resourceType, resourceSource);
    }

}

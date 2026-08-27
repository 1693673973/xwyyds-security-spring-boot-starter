package com.xwyyds;

public enum ResourceType {
    ANY("*", "任何资源"),
    API("API", "API资源"),
    DATA("DATA", "数据资源"),
    DATABASE_TABLE("DATABASE_TABLE", "数据库表"),
    DATABASE_RECORD("DATABASE_RECORD", "数据库表记录"),
    DATABASE_FIELD("DATABASE_FIELD", "数据库表字段");

    private final String code;

    private final String description;

    ResourceType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }
}

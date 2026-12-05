rootProject.name = "xwyyds-security-spring-boot-starter"
dependencyResolutionManagement {
    // 配置依赖解析仓库
    repositories {
        maven { url = uri("https://maven.aliyun.com/repository/public/") }
        mavenCentral()
        maven { url = uri("https://repo.spring.io/release") }
    }
}
include("xwyyds-security-starter")
include("xwyyds-security-autoconfigurer")
include("xwyyds-security-authentication")
include("xwyyds-security-core")
include("xwyyds-security-authorization")
include("xwyyds-security-permission")
include("xwyyds-security-permission-decision")
include("xwyyds-security-data-permission-mybatis-plus")

dependencies {
    api(project(":xwyyds-security-core"))//不能用implement，需要把依赖传递出去
    api(project(":xwyyds-security-autoconfigurer"))
    api(project(":xwyyds-security-authentication"))
    api(project(":xwyyds-security-authorization"))
    api(project(":xwyyds-security-permission"))
    api(project(":xwyyds-security-permission-decision"))

}

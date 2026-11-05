plugins {
    id("java")
}

dependencies {
    implementation("com.baomidou:mybatis-plus-jsqlparser:3.5.17")
    implementation(project(":xwyyds-security-permission"))
}
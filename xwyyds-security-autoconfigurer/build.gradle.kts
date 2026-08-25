
dependencies {
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    annotationProcessor("org.springframework.boot:spring-boot-autoconfigure-processor:4.0.6")

    implementation(project(":xwyyds-security-authentication"))
    implementation(project(":xwyyds-security-permission"))
}
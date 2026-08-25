import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    `java-library`
    id("org.springframework.boot") version "4.0.6" apply false//告诉构建系统不要尝试为 xwyyds-security-spring-boot-starter 项目构建可执行 jar
    id("io.spring.dependency-management") version "1.1.7"
    `maven-publish`
}

group = "com.xwyyds"
version = "1.0.0"
description = "xwyyds-security-spring-boot-starter"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}


allprojects {
    apply(plugin = "io.spring.dependency-management")
    dependencyManagement {
        // Spring Boot 的依赖管理可以在不将 Spring Boot 插件应用到项目的情况下使用。
        // SpringBootPlugin 类提供了一个 BOM_COORDINATES 常量，可用于导入 bom，而无需知道其 group ID、artifact ID 或版本。
        imports {
            mavenBom(SpringBootPlugin.BOM_COORDINATES)
        }
    }
}

dependencies {
    api(project(":xwyyds-security-starter"))
}

subprojects {
    apply(plugin = "java-library")
    group = rootProject.group
    version = rootProject.version

    repositories {
        maven { setUrl("https://maven.aliyun.com/repository/public/") }
        mavenCentral()
        if (version.toString().contains("-")) {
            maven { setUrl("https://repo.spring.io/milestone") }
        }
        if (version.toString().endsWith("-SNAPSHOT")) {
            maven { setUrl("https://repo.spring.io/snapshot") }
        }
    }

    dependencies {
        implementation("org.springframework.boot:spring-boot")
        implementation("org.springframework.boot:spring-boot-starter-aop:4.0.0-M2")
        implementation("org.jspecify:jspecify:1.0.0")

        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    }
    tasks.withType<Test> {
        useJUnitPlatform()
        failOnNoDiscoveredTests = false
    }

}

publishing {
    publications {
        create<MavenPublication>("maven") {//用于任务命名
            groupId = rootProject.group.toString()
            artifactId = "xwyyds-security-spring-boot-starter"
            version = rootProject.version.toString()

            from(components["java"])//表示把 Java 编译产物（jar）发布出去
        }
    }
}


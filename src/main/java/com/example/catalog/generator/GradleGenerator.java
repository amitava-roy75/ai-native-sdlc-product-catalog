package com.example.catalog.generator;

import com.example.catalog.util.FileUtil;
import org.springframework.stereotype.Component;

@Component
public class GradleGenerator {

    public void generate() throws Exception {

        String buildGradle = """
                plugins {
                    id 'java'
                    id 'org.springframework.boot' version '3.3.5'
                    id 'io.spring.dependency-management' version '1.1.6'
                }

                group = 'com.example'
                version = '0.0.1-SNAPSHOT'

                java {
                    sourceCompatibility = JavaVersion.VERSION_17
                }

                repositories {
                    mavenCentral()
                }

                dependencies {

                    implementation 'org.springframework.boot:spring-boot-starter-web'
                    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'

                    implementation 'org.projectlombok:lombok'

                    runtimeOnly 'org.postgresql:postgresql'

                    annotationProcessor 'org.projectlombok:lombok'

                    testImplementation 'org.springframework.boot:spring-boot-starter-test'
                }

                tasks.named('test') {
                    useJUnitPlatform()
                }
                """;

        FileUtil.writeFile(
                "generated-code/product-service/build.gradle",
                buildGradle
        );
    }
}
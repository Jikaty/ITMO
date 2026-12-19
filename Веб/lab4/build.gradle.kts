plugins {
    java
    war
}

group = "ru.itmo"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {

    compileOnly("jakarta.platform:jakarta.jakartaee-api:10.0.0")

    val lombok = "org.projectlombok:lombok:1.18.48"
    compileOnly(lombok)
    annotationProcessor(lombok)

    implementation("org.flywaydb:flyway-core:9.22.3")
    implementation("org.springframework:spring-webmvc:6.2.15")
    implementation("org.thymeleaf:thymeleaf-spring6:3.1.3.RELEASE")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(17)
}

tasks.processResources {
    filesMatching("db/migration/tables.sql") {
        name = "V1__init.sql"
    }
    filesMatching("db/migration/admin.sql") {
        name = "V2__disable_default_admin_password.sql"
    }
    filesMatching("db/migration/reports.sql") {
        name = "V3__reports.sql"
    }
}

tasks.war {
    archiveFileName.set("lab4.war")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

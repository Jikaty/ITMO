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
}

tasks.war {
    archiveFileName.set("lab3.war")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

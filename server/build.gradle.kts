plugins {
    java
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":shared"))

    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-websocket") // used by Member 2

    // SQLite
    implementation("org.xerial:sqlite-jdbc:3.46.1.0")
    implementation("org.hibernate.orm:hibernate-community-dialects")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

// Convenience alias so `./gradlew :server:run` works like the client modules.
tasks.register("run") {
    group = "application"
    description = "Alias for bootRun"
    dependsOn("bootRun")
}

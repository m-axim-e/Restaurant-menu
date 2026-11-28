plugins {
    `java-library`
}

dependencies {
    // 'api' so every module depending on :shared (server + both JavaFX clients)
    // gets Jackson automatically.
    api("com.fasterxml.jackson.core:jackson-databind:2.17.2")
    api("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2")
}

plugins {
    java
    application
    id("org.openjfx.javafxplugin")
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml", "javafx.media")
}

application {
    mainClass.set("com.restaurant.kitchen.KitchenClientApp")
}

dependencies {
    implementation(project(":shared"))

    implementation("org.springframework:spring-websocket:6.1.14")
    implementation("org.springframework:spring-messaging:6.1.14")
    implementation("org.glassfish.tyrus.bundles:tyrus-standalone-client:2.1.5")
}

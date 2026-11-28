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
}

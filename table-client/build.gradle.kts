plugins {
    java
    application
    id("org.openjfx.javafxplugin")
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainClass.set("com.restaurant.table.TableClientApp")
}

dependencies {
    implementation(project(":shared"))
}

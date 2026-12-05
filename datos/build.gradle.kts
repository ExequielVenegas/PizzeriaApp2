plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "cl.duoc.pizzeriaapp.datos"
    compileSdk = 37
    defaultConfig { minSdk = 31 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    testImplementation(libs.junit)
}
dependencies { implementation(project(":utilidades")) }
dependencies { implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3") }

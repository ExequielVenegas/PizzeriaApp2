plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "cl.duoc.pizzeriaapp.utilidades"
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

plugins {
    id("com.android.application") version "7.4.2" apply false
    id("org.jetbrains.kotlin.android") version "1.8.22" apply false
}

// Defines rootProject.ext.* values that the BlackBox engine module expects.
apply(from = "engine-ext.gradle")

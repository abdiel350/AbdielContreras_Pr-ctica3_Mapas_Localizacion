plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android") 
    id("com.google.gms.google-services")
}

android {

    namespace = "es.ua.eps.raw_filmoteca"

    compileSdk = 34

    defaultConfig {

        applicationId = "es.ua.eps.raw_filmoteca"

        minSdk = 24
        targetSdk = 34

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_17

        targetCompatibility =
            JavaVersion.VERSION_17
    }

    kotlinOptions {

        jvmTarget = "17"
    }

    buildFeatures {

        viewBinding = true
    }
}

dependencies {

    implementation ("com.github.bumptech.glide:glide:4.16.0")


    implementation(
        "androidx.core:core-ktx:1.12.0"
    )

    implementation(
        "androidx.appcompat:appcompat:1.6.1"
    )

    implementation(
        "com.google.android.material:material:1.11.0"
    )

    implementation(
        "androidx.constraintlayout:constraintlayout:2.1.4"
    )

    implementation(
        "androidx.activity:activity-ktx:1.8.2"
    )

    // Google Sign In
    implementation(
        "com.google.android.gms:play-services-auth:20.7.0"
    )

    // Firebase
    implementation( platform("com.google.firebase:firebase-bom:32.7.0" )
    )

    implementation(
        "com.google.firebase:firebase-auth"
    )

    implementation(
        "com.google.firebase:firebase-messaging"
    )
    implementation ("com.google.firebase:firebase-messaging-ktx")
    implementation("androidx.activity:activity:1.9.0")


    // Tests
    testImplementation(
        "junit:junit:4.13.2"
    )

    androidTestImplementation(
        "androidx.test.ext:junit:1.1.5"
    )

    androidTestImplementation(
        "androidx.test.espresso:espresso-core:3.5.1"
    )
    
// Maps & Location
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.android.gms:play-services-location:21.0.1")


}
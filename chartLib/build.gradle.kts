import info.git.versionHelper.getVersionText
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI

plugins {
    id("com.android.library")
    id("maven-publish")
    id("com.vanniktech.maven.publish") version "0.37.0"
}

android {
    namespace = "info.appdev.charting"
    defaultConfig {
        minSdk = 23
        compileSdk = 37

        // VERSION_NAME no longer available as of 4.1
        // https://issuetracker.google.com/issues/158695880
        buildConfigField("String", "VERSION_NAME", "\"${getVersionText()}\"")

        consumerProguardFiles.add(File("proguard-lib.pro"))

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    buildFeatures {
        buildConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true // this prevents "not mocked" error
    }
    packaging {
        jniLibs {
            // androidx.graphics:graphics-path ships a .so that llvm-strip cannot process;
            // keep it as-is to silence "Unable to strip" warnings.
            keepDebugSymbols += "**/libandroidx.graphics.path.so"
        }
    }
}

dependencies {
    lintChecks(project(":lint"))                                      // applies locally
    lintPublish(project(path = ":lint", configuration = "lintJar"))  // embeds in published AAR

    implementation("androidx.annotation:annotation:1.11.0")
    implementation("androidx.core:core:1.20.0")
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("com.github.AppDevNext.Logcat:LogcatCoreLib:3.4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testImplementation("org.mockito:mockito-inline:5.2.0")

    // Instrumented tests run on a device so that android.graphics.Matrix / RectF do real
    // math - the local JVM unit tests stub them out (unitTests.isReturnDefaultValues), which
    // is fine for pure-data tests but cannot exercise the viewport transform.
    androidTestImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
}

tasks.register<Jar>("androidSourcesJar") {
    archiveClassifier.set("sources")
    val main = project.extensions.getByType<com.android.build.api.dsl.LibraryExtension>().sourceSets["main"]
    from(main.java.directories + main.kotlin.directories)
}

group = project.findProperty("group")?.toString() ?: "info.AppDevNext"
var versionVersion = getVersionText()
println("Build version $versionVersion")

mavenPublishing {
    coordinates(
        groupId = project.findProperty("group")?.toString() ?: "info.AppDevNext",
        artifactId = "chartLib",
        version = "$versionVersion"
    )
    pom {
        name = "Android Chart"
        description =
            "A powerful Android chart view/graph view library, supporting line- bar- pie- radar- bubble- and candlestick charts as well as scaling, dragging and animations"
        inceptionYear = "2022"
        url = "https://github.com/AppDevNext/AndroidChart/"
        licenses {
            license {
                name = "The Apache License, Version 2.0"
                url = "http://www.apache.org/licenses/LICENSE-2.0.txt"
                distribution = "http://www.apache.org/licenses/LICENSE-2.0.txt"
            }
        }
        developers {
            developer {
                id = "AppDevNext"
                name = "AppDevNext"
                url = "https://github.com/AppDevNext/"
            }
        }
        scm {
            url = "https://github.com/AppDevNext/AndroidChart/"
            connection = "scm:git:git://github.com/AppDevNext/AndroidChart.git"
            developerConnection = "scm:git:ssh://git@github.com/AppDevNext/AndroidChart.git"
        }
    }

    // Github packages
    repositories {
        maven {
            version = "$versionVersion-SNAPSHOT"
            name = "GitHubPackages"
            url = URI("https://maven.pkg.github.com/AppDevNext/AndroidChart")
            credentials {
                username = System.getenv("GITHUBACTOR")
                password = System.getenv("GITHUBTOKEN")
            }
        }
    }
}

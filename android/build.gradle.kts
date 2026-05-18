allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

val newBuildDir: Directory =
    rootProject.layout.buildDirectory
        .dir("../../build")
        .get()
rootProject.layout.buildDirectory.value(newBuildDir)

subprojects {
    val newSubprojectBuildDir: Directory = newBuildDir.dir(project.name)
    project.layout.buildDirectory.value(newSubprojectBuildDir)
}

subprojects {
    // This line triggers immediate evaluation of the :app project
    project.evaluationDependsOn(":app")
}

tasks.register<Delete>("clean") {
    delete(rootProject.layout.buildDirectory)
}

// 1. Force NDK version during project evaluation for all modules
allprojects {
    val configureNdk = Action<Project> {
        if (plugins.hasPlugin("com.android.application") || 
            plugins.hasPlugin("com.android.library")) {
            extensions.configure<com.android.build.gradle.BaseExtension> {
                ndkVersion = "29.0.14206865"
            }
        }
    }

    if (state.executed) {
        configureNdk.execute(this)
    } else {
        afterEvaluate {
            configureNdk.execute(this)
        }
    }
}

// 2. The Final Override: This runs after ALL projects and plugins have been evaluated.
// This is critical to bypass the Flutter Gradle Plugin's consistency check by
// ensuring every module is set to 26.1.10909125 right before the build starts.
gradle.projectsEvaluated {
    allprojects {
        val android = extensions.findByName("android")
        if (android is com.android.build.gradle.BaseExtension) {
            android.ndkVersion = "29.0.14206865"
        }
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

    android {
    namespace = "com.nekozefix"
        compileSdk {
            version = release(37)
        }

        defaultConfig {
      applicationId = "com.nekozefix"
    minSdk = 26
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

      testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
          debug {
              enableUnitTestCoverage = true
          }
          release {
              optimization {
                  enable = true
                  packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
              }
          }
      }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }

        testOptions {
            unitTests.all { it.useJUnitPlatform() }
        }
    }

  dependencies {
      implementation(platform(libs.androidx.compose.bom))
      implementation(libs.androidx.core.ktx)
      implementation(libs.androidx.activity.compose)
      implementation(libs.androidx.lifecycle.runtime.ktx)
      implementation(libs.camerax.core)
      implementation(libs.camerax.camera2)
      implementation(libs.camerax.lifecycle)
      implementation(libs.camerax.view)
      implementation(libs.mlkit.pose.detection)
      implementation("com.google.mlkit:pose-detection:18.0.0-beta5")
      implementation(libs.androidx.compose.ui)
      implementation(libs.androidx.compose.ui.graphics)
      implementation(libs.androidx.compose.ui.tooling)
      implementation(libs.androidx.compose.material3)
      testImplementation(libs.kotlin.reflect)
      testImplementation(libs.junit.jupiter)
      testRuntimeOnly(libs.junit.platform.launcher)
      androidTestImplementation(libs.androidx.espresso.core)
      androidTestImplementation(libs.androidx.junit)
  }

// ドキュメント/CIが参照する標準名へのエイリアス（実体はAGPの createDebugUnitTestCoverageReport）
tasks.register("jacocoTestReport") {
    dependsOn("createDebugUnitTestCoverageReport")
}
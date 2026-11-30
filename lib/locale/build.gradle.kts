plugins {
  id("signal-library")
}

android {
  namespace = "org.signal.locale"
}

dependencies {
  implementation(project(":core:util"))
  implementation(libs.kotlinx.coroutines.core)

  testImplementation(testLibs.assertk)
  testImplementation(testLibs.kotlinx.coroutines.test)
}

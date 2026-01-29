plugins {
  // Root project only: centralize plugin versions.
  kotlin("jvm") version "1.9.25" apply false
  kotlin("plugin.spring") version "1.9.25" apply false
  kotlin("plugin.jpa") version "1.9.25" apply false
  id("org.springframework.boot") version "3.3.8" apply false
  id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
  group = "ktx"
  version = "0.1.0"
}

subprojects {
  repositories {
    mavenCentral()
  }
}

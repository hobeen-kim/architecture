plugins {
  kotlin("jvm")
  kotlin("plugin.spring")
  id("io.spring.dependency-management")
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation(platform("org.springframework.boot:spring-boot-dependencies:3.3.8"))

  implementation("org.springframework:spring-web")
  implementation("org.springframework.boot:spring-boot-starter-security")

  // Provided by the application at runtime; needed for compilation of security filter types.
  compileOnly("jakarta.servlet:jakarta.servlet-api")

  implementation("io.jsonwebtoken:jjwt-api:0.12.6")
  runtimeOnly("io.jsonwebtoken:jjwt-impl:0.12.6")
  runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.12.6")

  implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
  implementation(kotlin("reflect"))

  testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.withType<Test> {
  useJUnitPlatform()
}

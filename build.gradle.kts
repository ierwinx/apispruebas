plugins {
	java
	id("org.springframework.boot") version "4.2.1"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.ierwinx"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(27)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa") // entidades de BD
	implementation("org.springframework.boot:spring-boot-starter-validation") // validaciones de modelos
	implementation("org.springframework.boot:spring-boot-starter-webmvc") // controlles normales y controllers api rest
	implementation("org.springframework.boot:spring-boot-starter-hateoas") //para las paginaciones
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.1") // para los swggers
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
	implementation("org.springframework.boot:spring-boot-starter-cache") // cache de spring para manejo facil de ella
	implementation("com.github.ben-manes.caffeine:caffeine") // libreria que hara el cache
	runtimeOnly("org.postgresql:postgresql")
	testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	testImplementation("org.springframework.boot:spring-boot-starter-hateoas-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

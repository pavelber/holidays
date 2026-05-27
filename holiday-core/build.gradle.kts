plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    implementation("com.kosherjava:zmanim:2.5.0")
    testImplementation(kotlin("test"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

tasks.register<JavaExec>("printThisYearHolidays") {
    group = "application"
    description = "Prints this year's Israeli holiday opportunities."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.example.holidays.ConsoleMainKt")
}

tasks.test {
    useJUnitPlatform()
}

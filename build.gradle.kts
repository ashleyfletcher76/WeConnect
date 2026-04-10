plugins {
    id ("org.sonarqube") version "6.2.0.5505"
    id("com.diffplug.spotless") version "6.25.0" apply false
}

allprojects {
    repositories {
        mavenCentral()
    }
}
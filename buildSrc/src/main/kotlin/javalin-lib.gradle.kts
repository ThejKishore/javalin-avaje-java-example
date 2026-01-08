import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.gradle.kotlin.dsl.`java-library`

plugins{
    `java-library`
}

repositories{
    mavenCentral()
    mavenLocal()
}

dependencies{
    // https://mvnrepository.com/artifact/io.javalin/javalin-bundle
//    implementation("io.javalin:javalin-bundle:7.0.0-beta.1")
    implementation("io.javalin:javalin-bundle:6.7.0")
    // Dagger
    implementation("com.google.dagger:dagger:2.50")
    annotationProcessor("com.google.dagger:dagger-compiler")
}

tasks.withType<Test>().configureEach {
    // Configure all test Gradle tasks to use JUnitPlatform.
    useJUnitPlatform()

    // Log information about all test results, not only the failed ones.
    testLogging {
        events(
            TestLogEvent.FAILED,
            TestLogEvent.PASSED,
            TestLogEvent.SKIPPED
        )
    }
}
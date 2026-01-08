import gradle.kotlin.dsl.accessors._729aa7c1588b83738f7ec34c0a320432.implementation
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins{
    application

}

repositories{
    mavenCentral()
    mavenLocal()
}

dependencies{
    // https://mvnrepository.com/artifact/io.javalin/javalin-bundle
    implementation("io.javalin:javalin-bundle:6.7.0")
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
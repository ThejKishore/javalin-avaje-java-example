plugins{
    id("javalin-application")
}


dependencies{
    implementation(project(":utils"))
    implementation("io.avaje:avaje-inject:12.2")
    annotationProcessor("io.avaje:avaje-inject-generator:12.2")
    implementation("io.avaje:avaje-config:5.0")
    implementation("io.avaje:avaje-dynamic-logback:2.0")
    implementation("io.avaje:avaje-http-client:3.6")
    implementation("io.avaje:avaje-jsonb-jackson:3.9")
    //Open Telemetry
    // https://mvnrepository.com/artifact/io.opentelemetry/opentelemetry-api
    implementation("io.opentelemetry:opentelemetry-api:1.57.0")
    implementation("io.opentelemetry:opentelemetry-sdk:1.57.0")

    // OTLP exporter (Jaeger, Tempo, Honeycomb, etc.)
    implementation("io.opentelemetry:opentelemetry-exporter-otlp:1.57.0")

    // Logback + OpenTelemetry MDC bridge
    // https://mvnrepository.com/artifact/io.opentelemetry.instrumentation/opentelemetry-logback-mdc-1.0
    runtimeOnly("io.opentelemetry.instrumentation:opentelemetry-logback-mdc-1.0:2.23.0-alpha")
}

application {
    mainClass.set("com.tk.learn.Application")
}
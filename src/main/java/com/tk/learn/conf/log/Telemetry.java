package com.tk.learn.conf.log;
import io.avaje.config.Config;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SdkTracerProviderBuilder;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;

public class Telemetry {
    public static OpenTelemetry init() {
        SdkTracerProviderBuilder tracerProviderBuilder = SdkTracerProvider.builder();

        boolean enabled = Config.getBool("otel.enabled", false);
        if (enabled) {
            String endpoint = Config.get("otel.endpoint", "http://localhost:4317");
            var exporter = OtlpGrpcSpanExporter.builder()
                    .setEndpoint(endpoint)
                    .build();
            tracerProviderBuilder.addSpanProcessor(BatchSpanProcessor.builder(exporter).build());
        }

        var tracerProvider = tracerProviderBuilder.build();

        return OpenTelemetrySdk.builder()
                .setTracerProvider(tracerProvider)
                .buildAndRegisterGlobal();
    }
}

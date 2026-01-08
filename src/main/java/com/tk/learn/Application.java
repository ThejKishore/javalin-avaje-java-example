package com.tk.learn;

import com.tk.learn.conf.log.Telemetry;
import io.avaje.config.Config;
import io.avaje.inject.BeanScope;
import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder;
import io.javalin.validation.ValidationException;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Application {

    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        Telemetry.init();
        Tracer tracer = GlobalOpenTelemetry.getTracer("javalin-app");

        int serverPort  = Config.getInt("javalin.server.port", 7001);
        logger.info("Starting application on port {}", serverPort);
        System.out.println("Hello World");
        BeanScope beanScope = BeanScope.builder().build();
        TestEndpoints testEndpoints = beanScope.get(TestEndpoints.class);

        Javalin app = Javalin.create(
                config -> {
                    config.useVirtualThreads = true;
                    config.requestLogger.http((ctx,ms) -> logger.info("Access Log : >>>> "+ctx.method() + "  " + ctx.path() +"  took " + ms+ " ms"));
                    config.router.caseInsensitiveRoutes = true;
                    config.router.ignoreTrailingSlashes = true;
                    config.router.contextPath = "/api";
                    config.router.apiBuilder(() -> {
                        ApiBuilder.get("/hello", ctx -> ctx.result("Hello from /api/hello"));
                        ApiBuilder.get("/goodbye", ctx -> ctx.result("Goodbye from /api/goodbye"));
                    });
                })
                .exception(ValidationException.class, (e, ctx) -> ctx.status(400).result("Validation error: " + e.getErrors()))
                .exception(RuntimeException.class, (e, ctx) -> ctx.status(500).result("Internal server error: " + e.getMessage()))
                .start(serverPort);
        app.before(ctx -> {
            Span span = tracer.spanBuilder(ctx.method() + " " + ctx.path())
                    .setAttribute("http.method", ctx.method().toString())
                    .setAttribute("http.url", ctx.fullUrl())
                    .startSpan();

            Scope scope = span.makeCurrent();
            ctx.attribute("otelSpan", span);
            ctx.attribute("otelScope", scope);
        });

        app.after(ctx -> {
            Span span = ctx.attribute("otelSpan");
            Scope scope = ctx.attribute("otelScope");

            if (span != null) {
                span.setAttribute("http.status_code", ctx.status().toString());
                span.end();
            }
            if (scope != null) {
                scope.close();
            }
        });
        app.get("/", ctx -> ctx.result("Hello World"));
        testEndpoints.routes(app);
    }
}

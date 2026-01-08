package com.tk.learn;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.avaje.config.Config;
import io.avaje.http.client.HttpClient;
import io.avaje.http.client.JacksonBodyAdapter;
import io.javalin.Javalin;
import io.javalin.validation.ValidationError;
import io.javalin.validation.ValidationException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Singleton
public class TestEndpoints {

    private  static  final Logger log = LoggerFactory.getLogger(TestEndpoints.class);

    @Inject
    ServiceClass serviceClass;

    public void routes(Javalin app) {
        HttpClient client = HttpClient.builder()
                .baseUrl("https://jsonplaceholder.typicode.com")///todos/1"
                .bodyAdapter(new JacksonBodyAdapter(new ObjectMapper()))
                .build();
        log.debug("Adding test endpoints");
        app.get("/testHelloWorld", ctx -> ctx.result(serviceClass.getServiceMessage()));
        app.get("/testGreeting", ctx -> ctx.result(Config.get("another.greeting", "Hello World from fallback")));
        app.get("/exception", ctx -> { throw new RuntimeException("Test exception");});
        app.get("/todos", ctx -> {
            log.debug("Calling external service");
            HttpResponse<String> plainString = client.request()
                    .path("/todos/1")
                    .GET()
                    .asPlainString();
            log.debug("Got response from external service");
            ctx.result(plainString.body());
        });
        app.get("/validationexception", ctx -> {
            throw new ValidationException(Map.of("error", List.of(new ValidationError("Validation error",Map.of("field", "value")))));
        });
    }

}

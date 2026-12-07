package com.unir.gateway.decorator;

import com.unir.gateway.model.GatewayRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * This class is responsible for creating decorators for the GatewayRequest object.
 * It uses the ObjectMapper to convert the raw request body into a GatewayRequest object.
 * Depending on the HTTP method of the request, it creates a different decorator.
 */
@Component
@RequiredArgsConstructor
public class RequestDecoratorFactory {

    /**
     * Mapper propio en lugar de un bean: el JsonMapper autoconfigurado por Spring Boot es
     * @Primary y ganaría la inyección. Jackson 3 desactiva FAIL_ON_UNKNOWN_PROPERTIES por
     * defecto, así que se reactiva para mantener el comportamiento que había con Jackson 2.
     */
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();


    /**
     * This method creates a decorator for the GatewayRequest object.
     * It checks the HTTP method of the request and creates a different decorator depending on the method.
     * If the method is GET, it creates a GetRequestDecorator.
     * If the method is POST, it creates a PostRequestDecorator.
     * If the method is neither GET nor POST, it throws an IllegalArgumentException.
     *
     * @param request the GatewayRequest object to be decorated
     * @return a ServerHttpRequestDecorator that decorates the GatewayRequest object
     * @throws IllegalArgumentException if the HTTP method of the request is neither GET nor POST
     */
        public ServerHttpRequestDecorator getDecorator(GatewayRequest request) {
            return switch (request.getTargetMethod().name().toUpperCase()) {
                case "GET" -> new GetRequestDecorator(request);
                case "POST" -> new PostRequestDecorator(request, OBJECT_MAPPER);
                default -> throw new IllegalArgumentException("Invalid http method");
            };
        }
}

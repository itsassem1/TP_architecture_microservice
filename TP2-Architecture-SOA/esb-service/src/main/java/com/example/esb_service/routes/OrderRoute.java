package com.example.esb_service.routes;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.esb_service.dto.OrderRequest;
import com.example.esb_service.processors.OrderProcessor;
import com.fasterxml.jackson.core.JsonProcessingException;

@Component
public class OrderRoute extends RouteBuilder {

    private final OrderProcessor processor;

    public OrderRoute(OrderProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void configure() {

        // Invalid data or invalid JSON: answer 400 with a JSON message
        onException(IllegalArgumentException.class, JsonProcessingException.class)
                .handled(true)
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .setBody(simple("{\"error\":\"${exception.message}\"}"));

        String source = "platform-http:/api/orders";
        String target = "{{services.order.url}}/api/orders";
        String options = "&bridgeEndpoint=true&throwExceptionOnFailure=false";

        // POST: create an order
        from(source + "/add?httpMethodRestrict=POST")
                .unmarshal().json(JsonLibrary.Jackson, OrderRequest.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders("(?i)CamelHttp.*|Content-Length|Host")
                .to(target + "/add?httpMethod=POST" + options);

        // GET: list all orders
        from(source + "/all?httpMethodRestrict=GET")
                .removeHeaders("(?i)CamelHttp.*|Content-Length|Host")
                .to(target + "/all?httpMethod=GET" + options);
    }
}
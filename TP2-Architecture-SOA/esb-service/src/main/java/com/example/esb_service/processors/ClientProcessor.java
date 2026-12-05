package com.example.esb_service.processors;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import com.example.esb_service.dto.ClientDto;

@Component
public class ClientProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        ClientDto client = exchange.getMessage().getBody(ClientDto.class);

        if (client == null) {
            throw new IllegalArgumentException("Le client est obligatoire.");
        }
        if (client.getName() == null || client.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (client.getEmail() == null || !client.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("L'adresse email est invalide.");
        }
        if (client.getPhone() == null || client.getPhone().isBlank()) {
            throw new IllegalArgumentException("Le numero de telephone est obligatoire.");
        }
        if (client.getAddress() == null || client.getAddress().isBlank()) {
            throw new IllegalArgumentException("L'adresse est obligatoire.");
        }
    }
}
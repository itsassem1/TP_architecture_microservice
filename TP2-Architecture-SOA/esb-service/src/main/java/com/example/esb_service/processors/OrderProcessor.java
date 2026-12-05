package com.example.esb_service.processors;

import java.util.HashSet;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import com.example.esb_service.dto.OrderRequest;

@Component
public class OrderProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        OrderRequest order = exchange.getMessage().getBody(OrderRequest.class);

        if (order == null) {
            throw new IllegalArgumentException("La commande est obligatoire.");
        }
        if (order.getClientId() == null || order.getClientId().isBlank()) {
            throw new IllegalArgumentException("Le clientId est obligatoire.");
        }
        if (order.getProductIds() == null || order.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("productIds doit contenir au moins un identifiant.");
        }
        if (order.getProductIds().stream().anyMatch(id -> id == null || id.isBlank())) {
            throw new IllegalArgumentException("Les identifiants de produits ne doivent pas etre vides.");
        }
        if (new HashSet<>(order.getProductIds()).size() != order.getProductIds().size()) {
            throw new IllegalArgumentException("productIds ne doit pas contenir de doublons.");
        }
        if (order.getTotalAmount() != null
                && (!Double.isFinite(order.getTotalAmount()) || order.getTotalAmount() < 0)) {
            throw new IllegalArgumentException("Le montant total est invalide.");
        }
    }
}
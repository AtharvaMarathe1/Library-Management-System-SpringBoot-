package com.libra.circulationService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Calls inventoryService through Eureka (no fixed URL).
 *
 * Note: inventoryService registers itself as "library-service" in its
 * application.properties (the inventory and library names are swapped),
 * so that is the name used here.
 */
@FeignClient(name = "library-service")
public interface InventoryClient {

    @PostMapping("/api/book-copies/{copyId}/issue")
    void issueCopy(@PathVariable("copyId") Long copyId);

    @PostMapping("/api/book-copies/{copyId}/release")
    void releaseCopy(@PathVariable("copyId") Long copyId);
}

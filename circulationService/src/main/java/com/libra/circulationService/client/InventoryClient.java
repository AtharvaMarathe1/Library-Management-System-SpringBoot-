package com.libra.circulationService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.libra.circulationService.DTO.BookCopyDto;

/**
 * Calls inventoryService through Eureka (no fixed URL).
 *
 * Note: inventoryService registers itself as "library-service" in its
 * application.properties (the inventory and library names are swapped),
 * so that is the name used here.
 */
@FeignClient(name = "library-service")
public interface InventoryClient {

    /** Locks the lowest-numbered on-shelf copy of the book (-> RESERVED). */
    @PostMapping("/api/book-copies/reserve/book/{bookId}")
    BookCopyDto reserveLowestCopy(@PathVariable("bookId") Long bookId);

    /** Locks one specific copy (-> RESERVED). */
    @PostMapping("/api/book-copies/{copyId}/reserve")
    BookCopyDto reserveCopy(@PathVariable("copyId") Long copyId);

    @PostMapping("/api/book-copies/{copyId}/issue")
    void issueCopy(@PathVariable("copyId") Long copyId);

    @PostMapping("/api/book-copies/{copyId}/release")
    void releaseCopy(@PathVariable("copyId") Long copyId);
}

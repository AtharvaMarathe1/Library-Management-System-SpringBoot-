package com.libra.inventoryService.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.libra.inventoryService.model.BookCopy;
import com.libra.inventoryService.model.CreateCopiesRequest;
import com.libra.inventoryService.service.BookCopyService;

import java.util.List;

@RestController
@RequestMapping("/api/book-copies")
public class BookCopyController {

    private final BookCopyService service;

    public BookCopyController(BookCopyService service) {
        this.service = service;
    }

    /** API #1: create copies */
    @PostMapping("/bulk")
    public List<BookCopy> createCopies(@Valid @RequestBody CreateCopiesRequest req) {
        return service.createCopies(req);
    }

    /** Borrow-only: NOT_ISSUED -> ISSUED */
    @PostMapping("/borrow/{bookId}")
    public BookCopy borrow(@PathVariable Long bookId) {
        return service.borrow(bookId);
    }

    /** Return-only: ISSUED -> NOT_ISSUED */
    @PostMapping("/return/{bookId}")
    public BookCopy returnOne(@PathVariable Long bookId) {
        return service.returnOne(bookId);
    }

    
    @PostMapping("/swap/{bookId}")
    public BookCopyService.SwapResult swap(@PathVariable Long bookId) {
        return service.swapIssuedAndAvailable(bookId);
    }
}
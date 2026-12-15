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

    /** List copies: GET /api/book-copies, or GET /api/book-copies?bookId=5 for one book. */
    @GetMapping
    public List<BookCopy> list(@RequestParam(value = "bookId", required = false) Long bookId) {
        return service.list(bookId);
    }

    /** Reserve the lowest-numbered on-shelf copy of a book. Called by circulation-service for a new request. */
    @PostMapping("/reserve/book/{bookId}")
    public BookCopy reserveLowestCopy(@PathVariable Long bookId) {
        return service.reserveLowestCopy(bookId);
    }

    /** Reserve one specific copy (by copy id). */
    @PostMapping("/{copyId}/reserve")
    public BookCopy reserveCopy(@PathVariable Long copyId) {
        return service.reserveCopy(copyId);
    }

    /** Issue one specific copy (by copy id). Called by circulation-service on approval. */
    @PostMapping("/{copyId}/issue")
    public BookCopy issueCopy(@PathVariable Long copyId) {
        return service.issueCopy(copyId);
    }

    /** Release one specific copy (by copy id). Called by circulation-service on return. */
    @PostMapping("/{copyId}/release")
    public BookCopy releaseCopy(@PathVariable Long copyId) {
        return service.releaseCopy(copyId);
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
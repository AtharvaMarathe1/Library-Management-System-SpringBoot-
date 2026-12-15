package com.libra.circulationService.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libra.circulationService.Model.BorrowBook;
import com.libra.circulationService.Model.BorrowStatus;
import com.libra.circulationService.Services.BorrowServices;



@RestController
@RequestMapping("/borrow")
public class BorrowController {

    private final BorrowServices service;

    public BorrowController(BorrowServices service) {
        this.service = service;
    }

    // 1️⃣ CREATE
    @PostMapping
    public ResponseEntity<BorrowBook> create(
            @RequestParam Long bookcopyid,
            @RequestParam Long userid) {

        return ResponseEntity.ok(service.createRequest(bookcopyid, userid));
    }

    // 1b CREATE for a book: the lowest-numbered copy on the shelf is reserved automatically
    @PostMapping("/book")
    public ResponseEntity<BorrowBook> createForBook(
            @RequestParam Long bookId,
            @RequestParam Long userid) {

        return ResponseEntity.ok(service.createRequestForBook(bookId, userid));
    }

    // 2️⃣ DELETE
    @DeleteMapping
    public ResponseEntity<Void> delete(
            @RequestParam Long bookcopyid,
            @RequestParam Long userid) {

        service.deleteRequest(bookcopyid, userid);
        return ResponseEntity.noContent().build();
    }

    // 3️⃣ GET BY BOOK + USER
    @GetMapping("/one")
    public ResponseEntity<BorrowBook> getOne(
            @RequestParam Long bookcopyid,
            @RequestParam Long userid) {

        return ResponseEntity.ok(service.getByBookAndUser(bookcopyid, userid));
    }

    // 4️⃣ GET BY USER
    @GetMapping("/user/{userid}")
    public ResponseEntity<List<BorrowBook>> getByUser(@PathVariable Long userid) {
        return ResponseEntity.ok(service.getByUser(userid));
    }

    // 5️⃣ GET ALL
    @GetMapping
    public ResponseEntity<List<BorrowBook>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    // 6️⃣ UPDATE STATUS
    @PutMapping("/{id}/status")
    public ResponseEntity<BorrowBook> updateStatus(
            @PathVariable Long id,
            @RequestParam BorrowStatus status) {

        return ResponseEntity.ok(service.updateStatus(id, status));
    }
}


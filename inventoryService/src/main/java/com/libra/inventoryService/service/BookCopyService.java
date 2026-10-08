package com.libra.inventoryService.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.libra.inventoryService.model.BookCopy;
import com.libra.inventoryService.model.BookCopyStatus;
import com.libra.inventoryService.model.CreateCopiesRequest;
import com.libra.inventoryService.repository.BookCopyRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookCopyService {

    private final BookCopyRepository repo;

    public BookCopyService(BookCopyRepository repo) {
        this.repo = repo;
    }

    /** 1) Create N copies for a bookId with NOT_ISSUED */
    @Transactional
    public List<BookCopy> createCopies(CreateCopiesRequest req) {
        int start = repo.maxCopyNumberForBook(req.getBookId()) + 1;

        List<BookCopy> toSave = new ArrayList<>();
        for (int i = 0; i < req.getQuantity(); i++) {
            toSave.add(new BookCopy(req.getBookId(), start + i, BookCopyStatus.NOT_ISSUED));
        }
        return repo.saveAll(toSave);
    }

    /** Borrow-only: pick first NOT_ISSUED -> ISSUED */
    @Transactional
    public BookCopy borrow(Long bookId) {
        BookCopy copy = repo.findFirstByBookIdAndStatusOrderByIdAsc(bookId, BookCopyStatus.NOT_ISSUED)
                .orElseThrow(() -> new RuntimeException("No available copies for bookId=" + bookId));

        copy.setStatus(BookCopyStatus.ISSUED);
        return copy;
    }

    /** Return-only: pick first ISSUED -> NOT_ISSUED (by bookId) */
    @Transactional
    public BookCopy returnOne(Long bookId) {
        BookCopy copy = repo.findFirstByBookIdAndStatusOrderByIdAsc(bookId, BookCopyStatus.ISSUED)
                .orElseThrow(() -> new RuntimeException("No issued copies to return for bookId=" + bookId));

        copy.setStatus(BookCopyStatus.NOT_ISSUED);
        return copy;
    }

    /**
     * 2) EXACT behavior you described:
     * - first ISSUED -> NOT_ISSUED
     * - first NOT_ISSUED -> ISSUED
     * all in one transaction
     */
    @Transactional
    public SwapResult swapIssuedAndAvailable(Long bookId) {

        // 1) return one issued (if exists)
        BookCopy returned = repo.findFirstByBookIdAndStatusOrderByIdAsc(bookId, BookCopyStatus.ISSUED)
                .orElse(null);
        if (returned != null) {
            returned.setStatus(BookCopyStatus.NOT_ISSUED);
        }

        // 2) issue one available (must exist)
        BookCopy issued = repo.findFirstByBookIdAndStatusOrderByIdAsc(bookId, BookCopyStatus.NOT_ISSUED)
                .orElseThrow(() -> new RuntimeException("No available copies to issue for bookId=" + bookId));

        issued.setStatus(BookCopyStatus.ISSUED);

        return new SwapResult(returned, issued);
    }

    public record SwapResult(BookCopy returnedCopy, BookCopy issuedCopy) {}
}
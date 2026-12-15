package com.libra.inventoryService.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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

    /** All copies, or only the copies of one book when bookId is given. */
    public List<BookCopy> list(Long bookId) {
        if (bookId == null) {
            return repo.findAll(Sort.by("bookId", "copyNumber"));
        }
        return repo.findByBookIdOrderByCopyNumberAsc(bookId);
    }

    /**
     * Borrow request for a book: lock the on-shelf copy with the lowest copy
     * number (NOT_ISSUED -> RESERVED) until the request is approved or rejected.
     */
    @Transactional
    public BookCopy reserveLowestCopy(Long bookId) {
        BookCopy copy = repo.findFirstByBookIdAndStatusOrderByCopyNumberAsc(bookId, BookCopyStatus.NOT_ISSUED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "No copies of this book are on the shelf"));
        copy.setStatus(BookCopyStatus.RESERVED);
        return copy;
    }

    /** Borrow request for one specific copy: NOT_ISSUED -> RESERVED. */
    @Transactional
    public BookCopy reserveCopy(Long copyId) {
        BookCopy copy = repo.findByIdForUpdate(copyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book copy " + copyId + " not found"));
        if (copy.getStatus() != BookCopyStatus.NOT_ISSUED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book copy " + copyId + " is not on the shelf");
        }
        copy.setStatus(BookCopyStatus.RESERVED);
        return copy;
    }

    /** One specific copy: RESERVED (or NOT_ISSUED) -> ISSUED. Used when a borrow request is approved. */
    @Transactional
    public BookCopy issueCopy(Long copyId) {
        BookCopy copy = repo.findByIdForUpdate(copyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book copy " + copyId + " not found"));
        if (copy.getStatus() == BookCopyStatus.ISSUED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book copy " + copyId + " is already issued");
        }
        copy.setStatus(BookCopyStatus.ISSUED);
        return copy;
    }

    /** One specific copy: ISSUED or RESERVED -> NOT_ISSUED. Used on return, rejection or deletion. */
    @Transactional
    public BookCopy releaseCopy(Long copyId) {
        BookCopy copy = repo.findByIdForUpdate(copyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book copy " + copyId + " not found"));
        copy.setStatus(BookCopyStatus.NOT_ISSUED);
        return copy;
    }

    public record SwapResult(BookCopy returnedCopy, BookCopy issuedCopy) {}
}
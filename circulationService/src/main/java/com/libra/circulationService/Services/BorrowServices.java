package com.libra.circulationService.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.libra.circulationService.DTO.BookCopyDto;
import com.libra.circulationService.Exception.BorrowException;
import com.libra.circulationService.Model.BorrowBook;
import com.libra.circulationService.Model.BorrowStatus;
import com.libra.circulationService.Repository.BorrowOperations;
import com.libra.circulationService.client.InventoryClient;

import feign.FeignException;

/**
 * Borrow requests, kept in step with inventory:
 *   new request          -> copy RESERVED (locked)
 *   PENDING  -> APPROVED -> copy ISSUED
 *   PENDING  -> REJECTED -> copy back on the shelf
 *   APPROVED -> SUBMITTED (returned) or REJECTED -> copy back on the shelf
 *   delete a PENDING or APPROVED request -> copy back on the shelf
 * REJECTED and SUBMITTED are final.
 */
@Service
public class BorrowServices {

    private final BorrowOperations repo;
    private final InventoryClient inventory;

    public BorrowServices(BorrowOperations repo, InventoryClient inventory) {
        this.repo = repo;
        this.inventory = inventory;
    }

    // CREATE for a book: reserves the lowest-numbered copy on the shelf
    public BorrowBook createRequestForBook(Long bookId, Long userid) {
        BookCopyDto copy = callInventory(() -> inventory.reserveLowestCopy(bookId));
        return savePending(copy.getId(), userid);
    }

    // CREATE for one specific copy (reserves that copy)
    public BorrowBook createRequest(Long bookcopyid, Long userid) {
        callInventory(() -> inventory.reserveCopy(bookcopyid));
        return savePending(bookcopyid, userid);
    }

    private BorrowBook savePending(Long copyId, Long userid) {
        BorrowBook borrow = new BorrowBook();
        borrow.setBookcopyid(copyId);
        borrow.setUserid(userid);
        borrow.setStatus(BorrowStatus.PENDING);
        borrow.setIssueddate(LocalDate.now());
        try {
            return repo.save(borrow);
        } catch (RuntimeException e) {
            // Do not leave the copy locked if the request could not be stored.
            callInventory(() -> { inventory.releaseCopy(copyId); return null; });
            throw e;
        }
    }

    // DELETE
    public void deleteRequest(Long bookcopyid, Long userid) {

        BorrowBook borrow = repo.findByBookcopyidAndUserid(bookcopyid, userid)
                .orElseThrow(() -> new BorrowException("Borrow request not found"));

        // A pending (reserved) or approved (issued) copy goes back on the shelf.
        if (borrow.getStatus() == BorrowStatus.PENDING || borrow.getStatus() == BorrowStatus.APPROVED) {
            callInventory(() -> { inventory.releaseCopy(borrow.getBookcopyid()); return null; });
        }
        repo.delete(borrow);
    }

    // VIEW BY BOOK + USER
    public BorrowBook getByBookAndUser(Long bookcopyid, Long userid) {

        return repo.findByBookcopyidAndUserid(bookcopyid, userid)
                .orElseThrow(() -> new BorrowException("Borrow request not found"));
    }

    // VIEW BY USER
    public List<BorrowBook> getByUser(Long userid) {
        return repo.findByUserid(userid);
    }

    // VIEW ALL
    public List<BorrowBook> getAll() {
        return repo.findAll();
    }

    // UPDATE STATUS
    public BorrowBook updateStatus(Long borrowedBookId, BorrowStatus status) {

        BorrowBook borrow = repo.findById(borrowedBookId)
                .orElseThrow(() -> new BorrowException("Borrow record not found"));

        BorrowStatus old = borrow.getStatus();
        if (old == status) {
            return borrow;
        }
        if (old == BorrowStatus.REJECTED || old == BorrowStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This request is already closed (" + old + ")");
        }
        if (status == BorrowStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A request cannot go back to PENDING");
        }
        if (old == BorrowStatus.PENDING && status == BorrowStatus.SUBMITTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only an approved (borrowed) book can be returned");
        }

        Long copyId = borrow.getBookcopyid();
        if (status == BorrowStatus.APPROVED) {
            callInventory(() -> { inventory.issueCopy(copyId); return null; });
            borrow.setIssueddate(LocalDate.now());
            borrow.setReturndate(LocalDate.now().plusDays(14));
        } else {
            // REJECTED (from PENDING or APPROVED) or SUBMITTED (from APPROVED)
            callInventory(() -> { inventory.releaseCopy(copyId); return null; });
        }

        borrow.setStatus(status);
        return repo.save(borrow);
    }

    // Runs an inventory call and turns a Feign error into a clear HTTP error
    // (e.g. 409 "No copies of this book are on the shelf") instead of a generic 500.
    private <T> T callInventory(Supplier<T> call) {
        try {
            return call.get();
        } catch (FeignException e) {
            HttpStatus status = HttpStatus.resolve(e.status());
            if (status == null) {
                status = HttpStatus.SERVICE_UNAVAILABLE;
            }
            // Pull just the "message" field out of the inventory error JSON.
            String body = e.contentUTF8();
            String reason = e.getMessage();
            if (body != null) {
                Matcher m = Pattern.compile("\"message\"\\s*:\\s*\"([^\"]*)\"").matcher(body);
                if (m.find()) {
                    reason = m.group(1);
                }
            }
            throw new ResponseStatusException(status, reason);
        }
    }
}

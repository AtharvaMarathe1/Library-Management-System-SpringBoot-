package com.libra.circulationService.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.libra.circulationService.Exception.BorrowException;
import com.libra.circulationService.client.InventoryClient;

import feign.FeignException;
import com.libra.circulationService.Model.BorrowBook;
import com.libra.circulationService.Model.BorrowStatus;
import com.libra.circulationService.Repository.BorrowOperations;

@Service
public class BorrowServices {

    private final BorrowOperations repo;
    private final InventoryClient inventory;

    public BorrowServices(BorrowOperations repo, InventoryClient inventory) {
        this.repo = repo;
        this.inventory = inventory;
    }

    // CREATE
    public BorrowBook createRequest(Long bookcopyid, Long userid) {

        BorrowBook borrow = new BorrowBook();
        borrow.setBookcopyid(bookcopyid);
        borrow.setUserid(userid);
        borrow.setStatus(BorrowStatus.PENDING);
        borrow.setIssueddate(LocalDate.now());

        return repo.save(borrow);
    }

    // DELETE
    public void deleteRequest(Long bookcopyid, Long userid) {

        BorrowBook borrow = repo.findByBookcopyidAndUserid(bookcopyid, userid)
                .orElseThrow(() -> new BorrowException("Borrow request not found"));

        // Deleting an approved (still borrowed) record puts the copy back on the shelf.
        if (borrow.getStatus() == BorrowStatus.APPROVED) {
            callInventory(() -> inventory.releaseCopy(borrow.getBookcopyid()));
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
    // Keeps inventory in step: moving INTO APPROVED issues the copy,
    // moving OUT of APPROVED (returned = SUBMITTED, or rejected) releases it.
    public BorrowBook updateStatus(Long borrowedBookId, BorrowStatus status) {

        BorrowBook borrow = repo.findById(borrowedBookId)
                .orElseThrow(() -> new BorrowException("Borrow record not found"));

        BorrowStatus old = borrow.getStatus();
        if (status == BorrowStatus.APPROVED && old != BorrowStatus.APPROVED) {
            callInventory(() -> inventory.issueCopy(borrow.getBookcopyid()));
        } else if (old == BorrowStatus.APPROVED && status != BorrowStatus.APPROVED) {
            callInventory(() -> inventory.releaseCopy(borrow.getBookcopyid()));
        }

        borrow.setStatus(status);

        if (status == BorrowStatus.APPROVED) {
            borrow.setIssueddate(LocalDate.now());
            borrow.setReturndate(LocalDate.now().plusDays(14));
        }

        return repo.save(borrow);
    }

    // Runs an inventory call and turns a Feign error into a clear HTTP error
    // (e.g. 409 "copy already issued") instead of a generic 500.
    private void callInventory(Runnable call) {
        try {
            call.run();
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

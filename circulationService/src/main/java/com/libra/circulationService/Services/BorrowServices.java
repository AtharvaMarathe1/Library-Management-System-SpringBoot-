package com.libra.circulationService.Services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.libra.circulationService.Exception.BorrowException;
import com.libra.circulationService.Model.BorrowBook;
import com.libra.circulationService.Model.BorrowStatus;
import com.libra.circulationService.Repository.BorrowOperations;

@Service
public class BorrowServices {

    private final BorrowOperations repo;

    public BorrowServices(BorrowOperations repo) {
        this.repo = repo;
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

        borrow.setStatus(status);

        if (status == BorrowStatus.APPROVED) {
            borrow.setIssueddate(LocalDate.now());
            borrow.setReturndate(LocalDate.now().plusDays(14));
        }

        return repo.save(borrow);
    }
}

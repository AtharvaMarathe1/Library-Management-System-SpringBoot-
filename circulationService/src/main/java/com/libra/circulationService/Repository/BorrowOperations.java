package com.libra.circulationService.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.libra.circulationService.Model.BorrowBook;



@Repository
public interface BorrowOperations extends JpaRepository<BorrowBook, Long> {

    Optional<BorrowBook> findByBookcopyidAndUserid(Long bookcopyid, Long userid);

    List<BorrowBook> findByUserid(Long userid);

    void deleteByBookcopyidAndUserid(Long bookcopyid, Long userid);
}


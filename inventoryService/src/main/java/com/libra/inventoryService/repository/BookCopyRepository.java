package com.libra.inventoryService.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.libra.inventoryService.model.BookCopy;
import com.libra.inventoryService.model.BookCopyStatus;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<com.libra.inventoryService.model.BookCopy, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BookCopy> findFirstByBookIdAndStatusOrderByIdAsc(Long bookId, BookCopyStatus status);

    @Query("select coalesce(max(b.copyNumber), 0) from BookCopy b where b.bookId = :bookId")
    int maxCopyNumberForBook(@Param("bookId") Long bookId);

    List<BookCopy> findByBookIdOrderByCopyNumberAsc(Long bookId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<BookCopy> findFirstByBookIdAndStatusOrderByCopyNumberAsc(Long bookId, BookCopyStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookCopy b where b.id = :id")
    Optional<BookCopy> findByIdForUpdate(@Param("id") Long id);
}

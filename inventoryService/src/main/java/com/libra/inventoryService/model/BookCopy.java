package com.libra.inventoryService.model;


import jakarta.persistence.*;

@Entity
@Table(name = "book_copies",
       indexes = {
           @Index(name = "idx_bookid_status", columnList = "bookId,status")
       })
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookId;

    private Integer copyNumber;

    @Enumerated(EnumType.STRING)
    private BookCopyStatus status;

    public BookCopy() {}

    public BookCopy(Long bookId, Integer copyNumber, BookCopyStatus status) {
        this.bookId = bookId;
        this.copyNumber = copyNumber;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public Integer getCopyNumber() { return copyNumber; }
    public BookCopyStatus getStatus() { return status; }

    public void setStatus(BookCopyStatus status) { this.status = status; }
}
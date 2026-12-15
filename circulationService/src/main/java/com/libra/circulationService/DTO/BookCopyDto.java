package com.libra.circulationService.DTO;

/** A book copy as inventoryService returns it. */
public class BookCopyDto {
    private Long id;
    private Long bookId;
    private Integer copyNumber;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public Integer getCopyNumber() { return copyNumber; }
    public void setCopyNumber(Integer copyNumber) { this.copyNumber = copyNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

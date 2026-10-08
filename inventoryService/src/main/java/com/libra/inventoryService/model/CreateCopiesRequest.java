package com.libra.inventoryService.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateCopiesRequest {
    @NotNull
    private Long bookId;

    @Min(1)
    private int quantity;

    public Long getBookId() { return bookId; }
    public int getQuantity() { return quantity; }

    public void setBookId(Long bookId) { this.bookId = bookId; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

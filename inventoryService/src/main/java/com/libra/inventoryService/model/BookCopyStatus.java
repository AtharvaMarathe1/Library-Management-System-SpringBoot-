package com.libra.inventoryService.model;

public enum BookCopyStatus {
    ISSUED,
    NOT_ISSUED,
    /** Locked by a PENDING borrow request until it is approved or rejected. */
    RESERVED
}

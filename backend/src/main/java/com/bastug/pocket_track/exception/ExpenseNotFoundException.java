package com.bastug.pocket_track.exception;

public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException() {
        super("Gider kaydı bulunamadı.");
    }
}

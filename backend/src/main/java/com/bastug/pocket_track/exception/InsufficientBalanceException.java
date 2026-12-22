package com.bastug.pocket_track.exception;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException() {
        super("Yetersiz bakiye.");
    }
}

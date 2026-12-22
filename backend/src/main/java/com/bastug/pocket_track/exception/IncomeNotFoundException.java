package com.bastug.pocket_track.exception;

public class IncomeNotFoundException extends RuntimeException {
    public IncomeNotFoundException() {
        super("Gelir kaydı bulunamadı.");
    }
}

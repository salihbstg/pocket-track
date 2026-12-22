package com.bastug.pocket_track.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException() {
        super("Kullanıcı zaten kayıtlı.");
    }
}

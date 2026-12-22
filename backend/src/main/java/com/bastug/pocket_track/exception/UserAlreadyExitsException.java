package com.bastug.pocket_track.exception;

public class UserAlreadyExitsException extends RuntimeException {
    public UserAlreadyExitsException(){
        super("Kullanıcı zaten kayıtlı.");
    }
}

package com.bastug.pocket_track.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("Kullanıcı bulunamadı: " + username);
    }
}

package com.bastug.pocket_track.exception;

public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(){
        super("Kategori bulunamadı.");
    }
}

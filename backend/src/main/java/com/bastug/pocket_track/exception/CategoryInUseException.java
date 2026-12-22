package com.bastug.pocket_track.exception;

public class CategoryInUseException extends RuntimeException {
    public CategoryInUseException() {
        super("Bu kategori harcamalarda kullanıldığı için silinemez.");
    }
}

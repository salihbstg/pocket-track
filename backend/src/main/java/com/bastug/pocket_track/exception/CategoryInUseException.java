package com.bastug.pocket_track.exception;

public class CategoryInUseException extends RuntimeException {
    public CategoryInUseException() {
        super("Bu kategori gelir veya giderlerde kullanıldığı için silinemez.");
    }
}

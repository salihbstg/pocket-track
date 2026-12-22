package com.bastug.pocket_track.auth.dto;

public record LoginResponse(
        String accessToken,
        String type,
        long expiresIn
) {
}

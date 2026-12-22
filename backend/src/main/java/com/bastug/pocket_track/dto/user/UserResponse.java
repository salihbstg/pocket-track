package com.bastug.pocket_track.dto.user;

import java.math.BigDecimal;

public record UserResponse(
        Long id,
        String username,
        BigDecimal balance
) {
}

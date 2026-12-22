package com.bastug.pocket_track.security.jwt;

import com.bastug.pocket_track.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @Test
    @DisplayName("Token, kullanıcı adı subject ve kullanıcı id claim'iyle, HS256 ve ayarlı süreyle üretilir")
    void generateToken_buildsClaimsFromUserAndConfiguredExpiration() {
        // Arrange
        JwtService jwtService = new JwtService(jwtEncoder, new JwtProperties("unused", 3_600_000L));
        User user = new User();
        user.setId(42L);
        user.setUsername("alice");
        Jwt encoded = Jwt.withTokenValue("signed-token").header("alg", "HS256").subject("alice").build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encoded);

        // Act
        String token = jwtService.generateToken(user);

        // Assert
        assertThat(token).isEqualTo("signed-token");
        ArgumentCaptor<JwtEncoderParameters> params = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(params.capture());
        JwtClaimsSet claims = params.getValue().getClaims();
        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(claims.<Long>getClaim("id")).isEqualTo(42L);
        assertThat(Duration.between(claims.getIssuedAt(), claims.getExpiresAt()))
                .isEqualTo(Duration.ofMillis(3_600_000L));
        assertThat(params.getValue().getJwsHeader().getAlgorithm()).isEqualTo(MacAlgorithm.HS256);
    }

    @ParameterizedTest(name = "{0} ms -> {1} sn")
    @DisplayName("Süre milisaniyeden saniyeye çevrilir; kesirli kısım aşağı yuvarlanır")
    @CsvSource({
            "3600000, 3600",
            "1000,    1",     // JwtConfig'in izin verdiği alt sınır
            "1999,    1"
    })
    void getExpirationSeconds_convertsMillisToWholeSeconds(long millis, long expectedSeconds) {
        // Arrange
        JwtService jwtService = new JwtService(jwtEncoder, new JwtProperties("unused", millis));

        // Act
        long result = jwtService.getExpirationSeconds();

        // Assert
        assertThat(result).isEqualTo(expectedSeconds);
    }
}

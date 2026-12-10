package com.example.airportManager.security;

import com.example.airportManager.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Plain unit test for token generation/validation: no Spring context, no
 * database. jwt.signing-key / jwt.expiration are normally injected by Spring
 * via @Value; they're set directly with reflection here since this test
 * instantiates JwtUtil itself.
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86_400_000L);
    }

    private UserDetails userDetails(String email) {
        User user = User.builder()
                .email(email)
                .roles(Set.of())
                .build();
        return new CustomUserDetails(user);
    }

    @Test
    void generateToken_shouldProduceTokenThatRoundTripsUsernameAndValidates() {
        UserDetails userDetails = userDetails("pilot@airport.com");

        String token = jwtUtil.generateToken(userDetails);

        assertThat(jwtUtil.extractUsername(token)).isEqualTo("pilot@airport.com");
        assertThat(jwtUtil.validateToken(token, userDetails)).isTrue();
    }

    @Test
    void validateToken_shouldReturnFalse_whenTokenBelongsToAnotherUser() {
        UserDetails tokenOwner = userDetails("pilot@airport.com");
        UserDetails someoneElse = userDetails("other@airport.com");

        String token = jwtUtil.generateToken(tokenOwner);

        assertThat(jwtUtil.validateToken(token, someoneElse)).isFalse();
    }

    @Test
    void extractExpiration_shouldBeAfterIssuance() {
        UserDetails userDetails = userDetails("pilot@airport.com");

        String token = jwtUtil.generateToken(userDetails);

        assertThat(jwtUtil.extractExpiration(token)).isAfter(new Date());
    }
}

package com.primehaven.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthControllerTest {

    private UserAccountRepository users;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        users = mock(UserAccountRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService();
        jwtService.setSecret("PrimeHavenJWTSecretKeyForDevelopmentUseOnly");
        jwtService.setExpirationMs(3600000L);
        controller = new AuthController(jwtService, users, passwordEncoder);
    }

    @Test
    void registrationStoresHashedPasswordAndCreatesUserRoleToken() {
        when(users.existsByEmail("person@example.com")).thenReturn(false);
        when(users.saveAndFlush(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.register(new AuthController.RegisterRequest(
                "  New Person  ",
                "Person@Example.com",
                "customer-password"
        ));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        AuthController.AuthResponse body = assertInstanceOf(
                AuthController.AuthResponse.class, response.getBody());
        assertEquals("USER", body.user().role());
        assertEquals("New Person", body.user().name());
        assertTrue(passwordEncoder.matches(
                "customer-password",
                capturedSavedPasswordHash()
        ));
        assertTrue(jwtService.validateToken(body.token()));
    }

    @Test
    void loginUsesNormalizedEmailAndVerifiesPasswordHash() {
        UserAccount user = new UserAccount(
                "Existing Person",
                "person@example.com",
                passwordEncoder.encode("customer-password"),
                "USER"
        );
        when(users.findByEmail("person@example.com")).thenReturn(java.util.Optional.of(user));

        var response = controller.login(new AuthController.LoginRequest(
                " Person@Example.com ",
                "customer-password"
        ));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        AuthController.AuthResponse body = assertInstanceOf(
                AuthController.AuthResponse.class, response.getBody());
        assertEquals("person@example.com", body.user().email());
        assertTrue(jwtService.validateToken(body.token()));
    }

    private String capturedSavedPasswordHash() {
        var captor = org.mockito.ArgumentCaptor.forClass(UserAccount.class);
        verify(users).saveAndFlush(captor.capture());
        return captor.getValue().getPasswordHash();
    }
}

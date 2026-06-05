package com.artmarket;

import com.artmarket.dto.request.LoginRequest;
import com.artmarket.dto.request.RegisterRequest;
import com.artmarket.dto.response.AuthResponse;
import com.artmarket.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void register_client_returns_token() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("client-it@test.com");
        req.setPassword("password123");
        req.setRole(Role.CLIENT);

        ResponseEntity<AuthResponse> response = restTemplate
                .postForEntity("/api/auth/register", req, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isNotBlank();
        assertThat(response.getBody().getRole()).isEqualTo(Role.CLIENT);
    }

    @Test
    void register_artist_creates_profile() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("artist-it@test.com");
        req.setPassword("password123");
        req.setRole(Role.ARTIST);
        req.setDisplayName("Test Artist");

        ResponseEntity<AuthResponse> response = restTemplate
                .postForEntity("/api/auth/register", req, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getArtistProfileId()).isNotNull();
    }

    @Test
    void register_duplicate_email_returns_400() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("dup@test.com");
        req.setPassword("password123");
        req.setRole(Role.CLIENT);

        restTemplate.postForEntity("/api/auth/register", req, AuthResponse.class);
        ResponseEntity<String> second = restTemplate
                .postForEntity("/api/auth/register", req, String.class);

        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void login_with_valid_credentials_returns_token() {
        RegisterRequest reg = new RegisterRequest();
        reg.setEmail("login-test@test.com");
        reg.setPassword("secret123");
        reg.setRole(Role.CLIENT);
        restTemplate.postForEntity("/api/auth/register", reg, AuthResponse.class);

        LoginRequest login = new LoginRequest();
        login.setEmail("login-test@test.com");
        login.setPassword("secret123");

        ResponseEntity<AuthResponse> response = restTemplate
                .postForEntity("/api/auth/login", login, AuthResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getToken()).isNotBlank();
    }

    @Test
    void login_with_wrong_password_returns_403_or_401() {
        LoginRequest login = new LoginRequest();
        login.setEmail("nobody@test.com");
        login.setPassword("wrongpass");

        ResponseEntity<String> response = restTemplate
                .postForEntity("/api/auth/login", login, String.class);

        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void me_endpoint_returns_current_user() {
        RegisterRequest reg = new RegisterRequest();
        reg.setEmail("me-test@test.com");
        reg.setPassword("pass1234");
        reg.setRole(Role.CLIENT);
        AuthResponse auth = restTemplate
                .postForEntity("/api/auth/register", reg, AuthResponse.class).getBody();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(auth.getToken());
        ResponseEntity<String> response = restTemplate
                .exchange("/api/auth/me", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}

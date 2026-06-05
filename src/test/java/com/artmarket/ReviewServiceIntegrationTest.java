package com.artmarket;

import com.artmarket.dto.request.*;
import com.artmarket.dto.response.AuthResponse;
import com.artmarket.dto.response.ArtistProfileResponse;
import com.artmarket.dto.response.ArtistServiceResponse;
import com.artmarket.dto.response.OrderResponse;
import com.artmarket.entity.OrderStatus;
import com.artmarket.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private String clientToken;
    private String artistToken;
    private Long artistProfileId;
    private Long completedOrderId;

    @BeforeEach
    void setUp() {
        // Register artist + client
        AuthResponse artist = register("rev-artist-" + System.nanoTime(), Role.ARTIST);
        artistToken = artist.getToken();
        artistProfileId = artist.getArtistProfileId();

        AuthResponse client = register("rev-client-" + System.nanoTime(), Role.CLIENT);
        clientToken = client.getToken();

        // Create service
        ArtistServiceRequest svc = new ArtistServiceRequest();
        svc.setTitle("Review Test Service");
        svc.setPrice(BigDecimal.TEN);
        svc.setDeliveryDays(3);
        Long serviceId = restTemplate
                .exchange("/api/artist/services", HttpMethod.POST,
                        new HttpEntity<>(svc, bearer(artistToken)), ArtistServiceResponse.class)
                .getBody().getId();

        // Place order
        OrderRequest or = new OrderRequest();
        or.setServiceId(serviceId);
        or.setDescription("Need a review test");
        Long orderId = restTemplate
                .exchange("/api/orders", HttpMethod.POST,
                        new HttpEntity<>(or, bearer(clientToken)), OrderResponse.class)
                .getBody().getId();

        // Complete order via artist
        accept(orderId);
        changeStatus(orderId, OrderStatus.IN_PROGRESS);
        changeStatus(orderId, OrderStatus.WAITING_REVIEW);
        changeStatus(orderId, OrderStatus.COMPLETED);

        completedOrderId = orderId;
    }

    @Test
    void client_can_leave_review_after_completed() {
        ReviewRequest req = new ReviewRequest();
        req.setRating(5);
        req.setComment("Excellent work!");

        ResponseEntity<String> response = restTemplate
                .exchange("/api/orders/" + completedOrderId + "/review",
                        HttpMethod.POST, new HttpEntity<>(req, bearer(clientToken)), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void cannot_leave_review_twice() {
        ReviewRequest req = new ReviewRequest();
        req.setRating(4);
        req.setComment("Good");

        restTemplate.exchange("/api/orders/" + completedOrderId + "/review",
                HttpMethod.POST, new HttpEntity<>(req, bearer(clientToken)), String.class);

        ResponseEntity<String> second = restTemplate
                .exchange("/api/orders/" + completedOrderId + "/review",
                        HttpMethod.POST, new HttpEntity<>(req, bearer(clientToken)), String.class);

        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rating_is_recalculated_after_review() {
        ReviewRequest req = new ReviewRequest();
        req.setRating(4);
        req.setComment("Nice");
        restTemplate.exchange("/api/orders/" + completedOrderId + "/review",
                HttpMethod.POST, new HttpEntity<>(req, bearer(clientToken)), String.class);

        ArtistProfileResponse profile = restTemplate
                .getForObject("/api/artists/" + artistProfileId, ArtistProfileResponse.class);

        assertThat(profile.getAvgRating()).isEqualTo(4.0);
    }

    // ── helpers ──

    private AuthResponse register(String email, Role role) {
        RegisterRequest r = new RegisterRequest();
        r.setEmail(email + "@test.com");
        r.setPassword("pass1234");
        r.setRole(role);
        r.setDisplayName("Test User");
        return restTemplate.postForEntity("/api/auth/register", r, AuthResponse.class).getBody();
    }

    private void accept(Long orderId) {
        restTemplate.exchange("/api/artist/orders/" + orderId + "/accept",
                HttpMethod.PUT, new HttpEntity<>(bearer(artistToken)), OrderResponse.class);
    }

    private void changeStatus(Long orderId, OrderStatus status) {
        OrderStatusRequest r = new OrderStatusRequest();
        r.setStatus(status);
        restTemplate.exchange("/api/artist/orders/" + orderId + "/status",
                HttpMethod.PUT, new HttpEntity<>(r, bearer(artistToken)), OrderResponse.class);
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }
}

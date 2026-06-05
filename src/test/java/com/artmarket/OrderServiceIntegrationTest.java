package com.artmarket;

import com.artmarket.dto.request.*;
import com.artmarket.dto.response.AuthResponse;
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

/**
 * Integration test: full order lifecycle from creation to COMPLETED.
 */
class OrderServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private String clientToken;
    private String artistToken;
    private Long artistProfileId;
    private Long serviceId;

    @BeforeEach
    void setUp() {
        // Register artist
        RegisterRequest artistReg = new RegisterRequest();
        artistReg.setEmail("order-artist-" + System.nanoTime() + "@test.com");
        artistReg.setPassword("pass1234");
        artistReg.setRole(Role.ARTIST);
        artistReg.setDisplayName("Integration Artist");
        AuthResponse artistAuth = restTemplate
                .postForEntity("/api/auth/register", artistReg, AuthResponse.class).getBody();
        artistToken = artistAuth.getToken();
        artistProfileId = artistAuth.getArtistProfileId();

        // Register client
        RegisterRequest clientReg = new RegisterRequest();
        clientReg.setEmail("order-client-" + System.nanoTime() + "@test.com");
        clientReg.setPassword("pass1234");
        clientReg.setRole(Role.CLIENT);
        AuthResponse clientAuth = restTemplate
                .postForEntity("/api/auth/register", clientReg, AuthResponse.class).getBody();
        clientToken = clientAuth.getToken();

        // Artist creates a service
        ArtistServiceRequest svcReq = new ArtistServiceRequest();
        svcReq.setTitle("Portrait Drawing");
        svcReq.setPrice(BigDecimal.valueOf(50));
        svcReq.setDeliveryDays(7);
        ArtistServiceResponse svc = restTemplate
                .exchange("/api/artist/services", HttpMethod.POST,
                        new HttpEntity<>(svcReq, bearerHeaders(artistToken)),
                        ArtistServiceResponse.class).getBody();
        serviceId = svc.getId();
    }

    @Test
    void full_order_lifecycle() {
        // 1. Client places order
        OrderRequest orderReq = new OrderRequest();
        orderReq.setServiceId(serviceId);
        orderReq.setDescription("Draw my portrait");
        OrderResponse order = restTemplate
                .exchange("/api/orders", HttpMethod.POST,
                        new HttpEntity<>(orderReq, bearerHeaders(clientToken)),
                        OrderResponse.class).getBody();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        Long orderId = order.getId();

        // 2. Artist accepts
        OrderResponse accepted = restTemplate
                .exchange("/api/artist/orders/" + orderId + "/accept",
                        HttpMethod.PUT, new HttpEntity<>(bearerHeaders(artistToken)),
                        OrderResponse.class).getBody();
        assertThat(accepted.getStatus()).isEqualTo(OrderStatus.ACCEPTED);

        // 3. Artist starts work
        OrderStatusRequest inProgress = new OrderStatusRequest();
        inProgress.setStatus(OrderStatus.IN_PROGRESS);
        OrderResponse started = restTemplate
                .exchange("/api/artist/orders/" + orderId + "/status",
                        HttpMethod.PUT, new HttpEntity<>(inProgress, bearerHeaders(artistToken)),
                        OrderResponse.class).getBody();
        assertThat(started.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);

        // 4. Artist submits for review
        OrderStatusRequest waitingReview = new OrderStatusRequest();
        waitingReview.setStatus(OrderStatus.WAITING_REVIEW);
        restTemplate.exchange("/api/artist/orders/" + orderId + "/status",
                HttpMethod.PUT, new HttpEntity<>(waitingReview, bearerHeaders(artistToken)),
                OrderResponse.class);

        // 5. Artist completes
        OrderStatusRequest completed = new OrderStatusRequest();
        completed.setStatus(OrderStatus.COMPLETED);
        OrderResponse done = restTemplate
                .exchange("/api/artist/orders/" + orderId + "/status",
                        HttpMethod.PUT, new HttpEntity<>(completed, bearerHeaders(artistToken)),
                        OrderResponse.class).getBody();
        assertThat(done.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void client_cannot_order_in_pending_state_cancel_works() {
        OrderRequest orderReq = new OrderRequest();
        orderReq.setServiceId(serviceId);
        orderReq.setDescription("Cancel me");
        OrderResponse order = restTemplate
                .exchange("/api/orders", HttpMethod.POST,
                        new HttpEntity<>(orderReq, bearerHeaders(clientToken)),
                        OrderResponse.class).getBody();

        OrderResponse cancelled = restTemplate
                .exchange("/api/orders/" + order.getId() + "/cancel",
                        HttpMethod.PUT, new HttpEntity<>(bearerHeaders(clientToken)),
                        OrderResponse.class).getBody();

        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void artist_can_decline_pending_order() {
        OrderRequest orderReq = new OrderRequest();
        orderReq.setServiceId(serviceId);
        orderReq.setDescription("Decline me");
        OrderResponse order = restTemplate
                .exchange("/api/orders", HttpMethod.POST,
                        new HttpEntity<>(orderReq, bearerHeaders(clientToken)),
                        OrderResponse.class).getBody();

        OrderResponse declined = restTemplate
                .exchange("/api/artist/orders/" + order.getId() + "/decline",
                        HttpMethod.PUT, new HttpEntity<>(bearerHeaders(artistToken)),
                        OrderResponse.class).getBody();

        assertThat(declined.getStatus()).isEqualTo(OrderStatus.DECLINED);
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }
}

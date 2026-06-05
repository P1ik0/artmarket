package com.artmarket;

import com.artmarket.dto.request.ArtistProfileRequest;
import com.artmarket.dto.request.RegisterRequest;
import com.artmarket.dto.response.ArtistProfileResponse;
import com.artmarket.dto.response.ArtistSummaryResponse;
import com.artmarket.dto.response.AuthResponse;
import com.artmarket.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ArtistProfileServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void artist_profile_is_created_on_registration() {
        AuthResponse auth = registerArtist("profile-test-" + System.nanoTime());
        assertThat(auth.getArtistProfileId()).isNotNull();

        ArtistProfileResponse profile = restTemplate
                .getForObject("/api/artists/" + auth.getArtistProfileId(), ArtistProfileResponse.class);
        assertThat(profile.getDisplayName()).isNotBlank();
        assertThat(profile.getAvgRating()).isEqualTo(0.0);
    }

    @Test
    void artist_can_update_own_profile() {
        AuthResponse auth = registerArtist("update-test-" + System.nanoTime());

        ArtistProfileRequest req = new ArtistProfileRequest();
        req.setDisplayName("Updated Name");
        req.setBio("My updated bio");

        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(auth.getToken());
        ResponseEntity<ArtistProfileResponse> resp = restTemplate
                .exchange("/api/artist/profile", HttpMethod.PUT,
                        new HttpEntity<>(req, h), ArtistProfileResponse.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().getDisplayName()).isEqualTo("Updated Name");
        assertThat(resp.getBody().getBio()).isEqualTo("My updated bio");
    }

    @Test
    void catalog_returns_all_artists() {
        registerArtist("catalog-artist-" + System.nanoTime());

        ResponseEntity<List<ArtistSummaryResponse>> resp = restTemplate
                .exchange("/api/artists", HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<ArtistSummaryResponse>>() {});

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).isNotEmpty();
    }

    private AuthResponse registerArtist(String email) {
        RegisterRequest r = new RegisterRequest();
        r.setEmail(email + "@test.com");
        r.setPassword("pass1234");
        r.setRole(Role.ARTIST);
        r.setDisplayName("Test Artist");
        return restTemplate.postForEntity("/api/auth/register", r, AuthResponse.class).getBody();
    }
}

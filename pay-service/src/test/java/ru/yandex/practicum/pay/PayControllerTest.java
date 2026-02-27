package ru.yandex.practicum.pay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import ru.yandex.practicum.pay.config.SecurityConfig;
import ru.yandex.practicum.pay.model.PayRequest;
import ru.yandex.practicum.pay.model.UserBalance;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(PayController.class)
@Import(SecurityConfig.class)
class PayControllerTest {

    @MockitoBean
    private BalanceService balanceService;

    @MockitoBean
    private ReactiveJwtDecoder jwtDecoder;

    @Autowired
    private WebTestClient webTestClient;

    @BeforeEach
    void beforeTest() {
        clearInvocations(jwtDecoder);
        clearInvocations(balanceService);
    }

    @Test
    void payPost_notAuthorised() {
        String userId = "17";

        PayRequest payRequest = new PayRequest();
        payRequest.setUserId(userId);
        payRequest.setAmount(105L);

        webTestClient.post()
                .uri("/pay")
                .bodyValue(payRequest)
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void payPost() {
        String userId = "17";
        Long balance = 305L;

        when(balanceService.getBalance(userId)).thenReturn(balance);

        PayRequest payRequest = new PayRequest();
        payRequest.setUserId(userId);
        payRequest.setAmount(105L);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(jwtDecoder.decode("token")).thenReturn(Mono.just(jwt));

        webTestClient.post()
                .uri("/pay")
                .headers(headers -> headers.setBearerAuth("token"))
                .bodyValue(payRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserBalance.class)
                .value(userBalance -> {
                    assertEquals(userId, userBalance.getUserId());
                    assertEquals(200, userBalance.getBalance());
                });

        verify(balanceService).getBalance(userId);
    }

    @Test
    void payPost_minus() {
        String userId = "17";
        Long balance = 305L;

        when(balanceService.getBalance(userId)).thenReturn(balance);

        PayRequest payRequest = new PayRequest();
        payRequest.setUserId(userId);
        payRequest.setAmount(405L);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(jwtDecoder.decode("token")).thenReturn(Mono.just(jwt));

        webTestClient.post()
                .uri("/pay")
                .headers(headers -> headers.setBearerAuth("token"))
                .bodyValue(payRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserBalance.class)
                .value(userBalance -> {
                    assertEquals(userId, userBalance.getUserId());
                    assertEquals(-100, userBalance.getBalance());
                });

        verify(balanceService).getBalance(userId);
    }
}
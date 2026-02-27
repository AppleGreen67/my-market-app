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
import ru.yandex.practicum.pay.model.UserBalance;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(BalanceController.class)
@Import(SecurityConfig.class)
class BalanceControllerTest {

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
    void userIdBalanceGet_notAuthorised() {
        String userId = "17";

        webTestClient.get()
                .uri("/{userId}/balance", userId)
                .exchange()
                .expectStatus().isUnauthorized();

        verify(balanceService, never()).getBalance(userId);
    }

    @Test
    void userIdBalanceGet() {
        String userId = "17";
        Long balance = 305L;

        when(balanceService.getBalance(userId)).thenReturn(balance);

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(jwtDecoder.decode("token")).thenReturn(Mono.just(jwt));

        webTestClient.get()
                .uri("/{userId}/balance", userId)
                .headers(headers -> headers.setBearerAuth("token"))
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserBalance.class)
                .value(userBalance -> {
                    assertEquals(userId, userBalance.getUserId());
                    assertEquals(balance, userBalance.getBalance());
                });

        verify(balanceService).getBalance(userId);
    }
}
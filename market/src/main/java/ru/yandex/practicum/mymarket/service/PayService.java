package ru.yandex.practicum.mymarket.service;

import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.yandex.practicum.mymarket.model.PayRequest;
import ru.yandex.practicum.mymarket.model.UserBalance;

@Service
public class PayService {

    private final ReactiveOAuth2AuthorizedClientManager manager;

    public PayService(ReactiveOAuth2AuthorizedClientManager manager) {
        this.manager = manager;
    }

    private WebClient webClient = WebClient.create("http://pay:8080");

    public Mono<Boolean> checkBalance(String userId, Mono<Long> sum) {
        return manager.authorize(OAuth2AuthorizeRequest
                        .withClientRegistrationId("yandex")
                        .principal("system")
                        .build()) // Mono<OAuth2AuthorizedClient>
                .map(OAuth2AuthorizedClient::getAccessToken)
                .map(OAuth2AccessToken::getTokenValue)
                .flatMap(accessToken -> webClient.get()
                        .uri("/{userId}/balance", userId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(UserBalance.class)
                )
                .flatMap(userBalance -> sum.map(s -> userBalance.getBalance() - s >= 0));
    }

    public Mono<Boolean> pay(String userId, Long sum) {
        return manager.authorize(OAuth2AuthorizeRequest
                        .withClientRegistrationId("yandex")
                        .principal("system")
                        .build()) // Mono<OAuth2AuthorizedClient>
                .map(OAuth2AuthorizedClient::getAccessToken)
                .map(OAuth2AccessToken::getTokenValue)
                .flatMap(accessToken -> webClient.post()
                        .uri("/pay")
                        .bodyValue(createPayRequest(userId, sum))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .retrieve()
                        .bodyToMono(UserBalance.class))
                .map(userBalance -> userBalance.getBalance() >= 0);
    }

    private PayRequest createPayRequest(String userId, Long sum) {
        PayRequest payRequest = new PayRequest();
        payRequest.setUserId(userId);
        payRequest.setAmount(sum);
        return payRequest;
    }
}

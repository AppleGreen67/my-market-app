package ru.yandex.practicum.mymarket.service.user;

import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimAccessor;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserService implements IUserService {
    public Mono<String> getCurrentUserId() {
        return getCurrentOidcUser()
                .map(IdTokenClaimAccessor::getSubject)
                .switchIfEmpty(Mono.just("empty"));
    }

    public Mono<OidcUser> getCurrentOidcUser() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(authentication -> authentication instanceof OAuth2AuthenticationToken)
                .cast(OAuth2AuthenticationToken.class)
                .map(OAuth2AuthenticationToken::getPrincipal)
                .filter(principal -> principal instanceof OidcUser)
                .cast(OidcUser.class)
                .onErrorResume(e -> {
                    System.out.println("Ошибка при получени аутентифицированного пользователя: {}" + e.getMessage());
                    return Mono.empty();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.out.println("Не нашли аутентифицированного пользователя");
                    return Mono.empty();
                }));
    }
}

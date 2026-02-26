package ru.yandex.practicum.mymarket.service.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class UserService implements IUserService {
    public Mono<String> getCurrentUserId() {

        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getName)
                .onErrorResume(e -> {
                    System.out.println("Ошибка при получени аутентифицированного пользователя: {}" + e.getMessage());
                    return Mono.just("empty");
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.out.println("Не нашли аутентифицированного пользователя");
                    return Mono.just("empty");
                }));
    }

}

package ru.yandex.practicum.mymarket.utils;

import reactor.core.publisher.Mono;

public class UserUtils {
    public static Mono<Boolean> isLogged(String userId) {
        System.out.println(":::::: "+userId);
        return Mono.just(!"empty".equals(userId));
    }
}

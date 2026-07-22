package com.commitlens.core.diffclient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

/**
 * Thin client around the Python diff-service. Keeps the diffing algorithm and
 * syntax highlighting out of the Java codebase entirely -- core-api only ever
 * deals with the already-rendered result.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DiffServiceClient {

    private final WebClient diffServiceWebClient;

    public FileDiff computeDiff(DiffRequest request) {
        return diffServiceWebClient.post()
                .uri("/api/v1/diff")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FileDiff.class)
                .retryWhen(Retry.backoff(2, Duration.ofMillis(200))
                        .filter(this::isRetryable))
                .timeout(Duration.ofSeconds(5))
                .doOnError(ex -> log.warn("diff-service call failed for {}: {}", request.filePath(), ex.getMessage()))
                .onErrorResume(ex -> Mono.just(fallbackDiff(request)))
                .block();
    }

    private boolean isRetryable(Throwable throwable) {
        return true;
    }

    private FileDiff fallbackDiff(DiffRequest request) {
        log.error("Returning empty fallback diff for {} because diff-service was unreachable", request.filePath());
        return new FileDiff(request.filePath(), request.changeType(), 0, 0, java.util.List.of());
    }
}

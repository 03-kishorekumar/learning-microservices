// This class is mainly adding event listeners so see what Resilience 4j is doing in console.
// Defines WHAT to LOG when Resilience 4j behaves
package com.learning.project_service.Config;


import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration      // This class contains Bean definitions.
@RequiredArgsConstructor    // Automatically generates constructor for all final fields.
@Slf4j      // Provides logging functionality
public class Resilience4jConfig
{
    private final RetryRegistry retryRegistry;      // Its a container/manager of Retry instances.

    private final CircuitBreakerRegistry circuitBreakerRegistry;    // This manages Circuit Breaker instances.

    @PostConstruct  // Run this method automatically after Spring creates this bean and injects its dependencies.
    public void registerEventListeners()
    {

        // Retry event listeners
        // These log EVERY retry attempt scan clearly see retry behavior in console

        Retry retry = retryRegistry.retry("taskResilienceRetry");

        log.info(
                "Retry '{}' loaded | maxAttempts={} | waitDuration={}",
                retry.getName(),
                retry.getRetryConfig().getMaxAttempts()
//                retry.getRetryConfig().getWaitDuration()
        );

        retry.getEventPublisher()
                // listener runs whenever Resilience 4j performs retry.
                .onRetry(event -> log.warn(
                        ">>> RETRY ATTEMPT #{} for '{}' | Reason: {}",
                        event.getNumberOfRetryAttempts(),
                        event.getName(),
                        event.getLastThrowable().getMessage()
                ))
                .onSuccess(event -> log.info(
                        ">>> RETRY SUCCESS after {} attempt(s) for '{}'",
                        event.getNumberOfRetryAttempts(),
                        event.getName()
                ))
                .onError(event -> log.error(
                        ">>> ALL RETRIES EXHAUSTED for '{}' after {} attempts",
                        event.getName(),
                        event.getNumberOfRetryAttempts()
                ));


        // Circuit Breaker event listeners
        // Logs every state transition:
        // CLOSED → OPEN → HALF_OPEN → CLOSED
        CircuitBreaker circuitBreaker = circuitBreakerRegistry
                .circuitBreaker("taskResilienceBreaker");

        circuitBreaker.getEventPublisher()
                .onStateTransition(event -> log.warn(
                        ">>> CIRCUIT BREAKER '{}' STATE CHANGE: {} → {}",
                        event.getCircuitBreakerName(),
                        event.getStateTransition().getFromState(),
                        event.getStateTransition().getToState()
                ))
                .onCallNotPermitted(event -> log.warn(
                        ">>> CIRCUIT BREAKER '{}' is OPEN — call blocked immediately",
                        event.getCircuitBreakerName()
                ))
                .onError(event -> log.warn(
                        ">>> CIRCUIT BREAKER '{}' recorded failure | rate: {}%",
                        event.getCircuitBreakerName(),
                        circuitBreakerRegistry.circuitBreaker(event.getCircuitBreakerName()).getMetrics().getFailureRate()
                ));
    }

}

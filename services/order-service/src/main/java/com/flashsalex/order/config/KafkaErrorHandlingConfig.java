package com.flashsalex.order.config;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

@Configuration
public class KafkaErrorHandlingConfig {
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        ExponentialBackOff backOff = new ExponentialBackOff(1_000L, 2.0);
        backOff.setMaxInterval(10_000L);
        backOff.setMaxElapsedTime(60_000L);
        DefaultErrorHandler handler = new DefaultErrorHandler(
                (ConsumerRecord<?, ?> record, Exception exception) -> {
                    // Spring Kafka's recoverer publishes exhausted records to <topic>.DLT.
                    // The DLT topic should be provisioned in production with matching partitions.
                    kafkaTemplate.send(record.topic() + ".DLT",
                            String.valueOf(record.key()),
                            String.valueOf(record.value()));
                },
                backOff
        );
        handler.setRetryListeners((record, ex, deliveryAttempt) -> {
            // Delivery attempt is available for metrics/logging instrumentation.
        });
        return handler;
    }
}

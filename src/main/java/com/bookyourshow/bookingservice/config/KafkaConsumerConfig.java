package com.bookyourshow.bookingservice.config;

import com.bookyourshow.bookingservice.booking.event.PaymentSuccessfulEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaConsumerConfig.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaConsumerConfig(
            KafkaTemplate<String, Object> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Bean
    public ConsumerFactory<String, PaymentSuccessfulEvent>
    paymentConsumerFactory() {

        JsonDeserializer<PaymentSuccessfulEvent> deserializer =
                new JsonDeserializer<>(
                        PaymentSuccessfulEvent.class
                );

        deserializer.addTrustedPackages(
                "com.bookyourshow.bookingservice.booking.event"
        );

        // Ignore producer's Java type header
        deserializer.setUseTypeHeaders(false);

        Map<String, Object> props = new HashMap<>();

        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:9092"
        );

        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "booking-service"
        );

        props.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );

        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {

        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) -> {

                            String dltTopic =
                                    record.topic() + "-dlt";

                            log.error(
                                    "🚨 Kafka message failed. Sending to DLT | topic={} | partition={} | offset={} | dltTopic={} | error={}",
                                    record.topic(),
                                    record.partition(),
                                    record.offset(),
                                    dltTopic,
                                    exception.getMessage()
                            );

                            return new TopicPartition(
                                    dltTopic,
                                    record.partition()
                            );
                        }
                );

        FixedBackOff backOff =
                new FixedBackOff(
                        1000L,
                        3L
                );

        return new DefaultErrorHandler(
                recoverer,
                backOff
        );
    }

    @Bean(name = "paymentKafkaListenerContainerFactory")
    public ConcurrentKafkaListenerContainerFactory<
            String,
            PaymentSuccessfulEvent
            > paymentKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<
                String,
                PaymentSuccessfulEvent
                > factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(
                paymentConsumerFactory()
        );

        factory.setCommonErrorHandler(
                kafkaErrorHandler()
        );

        return factory;
    }
}
package com.online.service.user.config;

import com.online.service.user.component.TicketEventConsumer.TicketEventMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String bootstrapServers;

    @Value("${KAFKA_CONSUMER_GROUP:user-service-group}")
    private String consumerGroup;

    @Bean
    public ConsumerFactory<String, TicketEventMessage> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroup);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonMapper jsonMapper = JsonMapper.builder()
                .findAndAddModules()
                .build();

        JacksonJsonDeserializer<TicketEventMessage> valueDeserializer =
                new JacksonJsonDeserializer<>(TicketEventMessage.class, jsonMapper);
        valueDeserializer.setUseTypeHeaders(false);
        valueDeserializer.trustedPackages("com.online.service.user.component");

        ErrorHandlingDeserializer<String> keyErrorDeserializer =
                new ErrorHandlingDeserializer<>(new StringDeserializer());
        ErrorHandlingDeserializer<TicketEventMessage> valueErrorDeserializer =
                new ErrorHandlingDeserializer<>(valueDeserializer);

        return new DefaultKafkaConsumerFactory<>(
                props,
                keyErrorDeserializer,
                valueErrorDeserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TicketEventMessage> kafkaListenerContainerFactory(
            ConsumerFactory<String, TicketEventMessage> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, TicketEventMessage> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}

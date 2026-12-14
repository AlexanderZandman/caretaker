package eai.caretaker.patient.messaging.config;

import eai.caretaker.common.profile.ProfileChannels;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class ProfileMessagingConfig {

    @Bean
    Queue profileRequestQueue() {
        return QueueBuilder.durable(ProfileChannels.REQUEST_QUEUE)
                .ttl(5_000)
                .build();
    }

    /** Publish-subscribe channel for patient events; subscribers declare and bind their own queues. */
    @Bean
    TopicExchange patientEventsExchange() {
        return new TopicExchange(ProfileChannels.PATIENT_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}

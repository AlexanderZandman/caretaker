package eai.caretaker.riskassessment.messaging.config;

import eai.caretaker.common.profile.ProfileChannels;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RiskMessagingConfig {

    public static final String PROFILE_QUEUE = "riskassessment.patient-profile";
    public static final String PROFILE_DLQ = PROFILE_QUEUE + ".dlq";

    @Bean
    TopicExchange patientEventsExchange() {
        return new TopicExchange(ProfileChannels.PATIENT_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    Queue patientProfileQueue() {
        return QueueBuilder.durable(PROFILE_QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(PROFILE_DLQ)
                .build();
    }

    @Bean
    Queue patientProfileDeadLetterQueue() {
        return QueueBuilder.durable(PROFILE_DLQ).build();
    }

    @Bean
    Binding patientProfileBinding(Queue patientProfileQueue, TopicExchange patientEventsExchange) {
        return BindingBuilder.bind(patientProfileQueue)
                .to(patientEventsExchange)
                .with(ProfileChannels.PROFILE_UPDATED_KEY);
    }

    @Bean
    MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}

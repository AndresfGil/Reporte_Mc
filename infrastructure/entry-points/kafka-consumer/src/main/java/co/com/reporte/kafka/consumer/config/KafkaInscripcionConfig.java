package co.com.reporte.kafka.consumer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.reactive.ReactiveKafkaConsumerTemplate;
import reactor.kafka.receiver.ReceiverOptions;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;

@Configuration
public class KafkaInscripcionConfig {

    @Bean("inscripcionReceiverOptions")
    public ReceiverOptions<String, String> inscripcionReceiverOptions(
            @Value(value = "${adapters.kafka.consumer.inscripcion-topic}") String topic,
            KafkaProperties kafkaProperties,
            SslBundles sslBundles) throws UnknownHostException {
        kafkaProperties.setClientId(InetAddress.getLocalHost().getHostName() + "-inscripcion");
        ReceiverOptions<String, String> basicReceiverOptions =
                ReceiverOptions.create(kafkaProperties.buildConsumerProperties(sslBundles));
        return basicReceiverOptions.subscription(Collections.singletonList(topic));
    }

    @Bean("inscripcionKafkaConsumerTemplate")
    public ReactiveKafkaConsumerTemplate<String, String> inscripcionKafkaConsumerTemplate(
            @org.springframework.beans.factory.annotation.Qualifier("inscripcionReceiverOptions") ReceiverOptions<String, String> kafkaReceiverOptions) {
        return new ReactiveKafkaConsumerTemplate<>(kafkaReceiverOptions);
    }
}


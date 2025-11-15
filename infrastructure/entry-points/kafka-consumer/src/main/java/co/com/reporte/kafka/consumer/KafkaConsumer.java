package co.com.reporte.kafka.consumer;

import co.com.reporte.kafka.consumer.mapper.BootcampEventMapper;
import co.com.reporte.usecase.bootcamp.BootcampUseCase;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.reactive.ReactiveKafkaConsumerTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@Log4j2
public class KafkaConsumer {
    private final ReactiveKafkaConsumerTemplate<String, String> kafkaConsumer;
    private final BootcampUseCase bootcampUseCase;

    public KafkaConsumer(
            @Qualifier("reactiveKafkaConsumerTemplate") ReactiveKafkaConsumerTemplate<String, String> kafkaConsumer,
            BootcampUseCase bootcampUseCase) {
        this.kafkaConsumer = kafkaConsumer;
        this.bootcampUseCase = bootcampUseCase;
    }

    @EventListener(ApplicationStartedEvent.class)
    public Flux<Void> listenMessages() {
        return kafkaConsumer
                .receiveAutoAck()
                .publishOn(Schedulers.newBoundedElastic(Schedulers.DEFAULT_BOUNDED_ELASTIC_SIZE, Schedulers.DEFAULT_BOUNDED_ELASTIC_QUEUESIZE, "kafka"))
                .flatMap(record -> {
                    try {
                        var bootcamp = BootcampEventMapper.toBootcamp(record.value());
                        return bootcampUseCase.guardarBootcamp(bootcamp)
                                .doOnSuccess(saved -> log.info("Bootcamp guardado exitosamente. ID: {}", saved.getId()))
                                .doOnError(error -> log.error("Error al guardar bootcamp. ID: {}", bootcamp.getId(), error))
                                .then();
                    } catch (Exception e) {
                        log.error("Error al procesar evento de bootcamp", e);
                        return Mono.empty();
                    }
                })
                .doOnError(error -> log.error("Error processing kafka record", error))
                .retry()
                .repeat();
    }
}

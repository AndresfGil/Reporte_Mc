package co.com.reporte.kafka.consumer;

import co.com.reporte.kafka.consumer.mapper.PersonaInscritaEventMapper;
import co.com.reporte.model.bootcamp.PersonaInfo;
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
public class InscripcionKafkaConsumer {
    
    private final ReactiveKafkaConsumerTemplate<String, String> kafkaConsumer;
    private final BootcampUseCase bootcampUseCase;

    public InscripcionKafkaConsumer(
            @Qualifier("inscripcionKafkaConsumerTemplate") ReactiveKafkaConsumerTemplate<String, String> kafkaConsumer,
            BootcampUseCase bootcampUseCase) {
        this.kafkaConsumer = kafkaConsumer;
        this.bootcampUseCase = bootcampUseCase;
    }

    @EventListener(ApplicationStartedEvent.class)
    public Flux<Void> listenInscripcionMessages() {
        return kafkaConsumer
                .receiveAutoAck()
                .publishOn(Schedulers.newBoundedElastic(Schedulers.DEFAULT_BOUNDED_ELASTIC_SIZE, Schedulers.DEFAULT_BOUNDED_ELASTIC_QUEUESIZE, "kafka-inscripcion"))
                .flatMap(record -> {
                    try {
                        var eventData = PersonaInscritaEventMapper.toEventData(record.value());
                        
                        PersonaInfo persona = PersonaInfo.builder()
                                .id(eventData.getPersonaId())
                                .nombre(eventData.getNombre())
                                .correo(eventData.getCorreo())
                                .build();
                        
                        return bootcampUseCase.agregarPersona(eventData.getBootcampId(), persona)
                                .doOnSuccess(bootcamp -> log.info("Persona agregada exitosamente al bootcamp. BootcampId: {}, PersonaId: {}, Nombre: {}", 
                                        eventData.getBootcampId(), eventData.getPersonaId(), eventData.getNombre()))
                                .doOnError(error -> log.error("Error al agregar persona al bootcamp. BootcampId: {}, PersonaId: {}", 
                                        eventData.getBootcampId(), eventData.getPersonaId(), error))
                                .then();
                    } catch (Exception e) {
                        log.error("Error al procesar evento de inscripción", e);
                        return Mono.empty();
                    }
                })
                .doOnError(error -> log.error("Error processing kafka inscripcion record", error))
                .retry()
                .repeat();
    }
}


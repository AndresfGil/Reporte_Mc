package co.com.reporte.model.bootcamp.gateways;

import co.com.reporte.model.bootcamp.Bootcamp;
import co.com.reporte.model.bootcamp.PersonaInfo;
import reactor.core.publisher.Mono;

public interface BootcampRepository {
    Mono<Bootcamp> guardar(Bootcamp bootcamp);
    Mono<Bootcamp> agregarPersona(String bootcampId, PersonaInfo persona);
}


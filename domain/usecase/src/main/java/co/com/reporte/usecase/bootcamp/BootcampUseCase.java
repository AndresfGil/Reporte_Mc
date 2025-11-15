package co.com.reporte.usecase.bootcamp;

import co.com.reporte.model.bootcamp.Bootcamp;
import co.com.reporte.model.bootcamp.PersonaInfo;
import co.com.reporte.model.bootcamp.gateways.BootcampRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class BootcampUseCase {

    private final BootcampRepository bootcampRepository;

    public Mono<Bootcamp> guardarBootcamp(Bootcamp bootcamp) {
        return bootcampRepository.guardar(bootcamp);
    }

    public Mono<Bootcamp> agregarPersona(String bootcampId, PersonaInfo persona) {
        return bootcampRepository.agregarPersona(bootcampId, persona);
    }
}


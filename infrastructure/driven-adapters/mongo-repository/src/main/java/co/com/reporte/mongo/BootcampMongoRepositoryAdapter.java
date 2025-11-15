package co.com.reporte.mongo;

import co.com.reporte.mongo.document.BootcampDocument;
import co.com.reporte.mongo.document.PersonaDocument;
import co.com.reporte.mongo.helper.AdapterOperations;
import co.com.reporte.model.bootcamp.Bootcamp;
import co.com.reporte.model.bootcamp.PersonaInfo;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class BootcampMongoRepositoryAdapter extends AdapterOperations<Bootcamp, BootcampDocument, String, BootcampMongoRepository>
        implements co.com.reporte.model.bootcamp.gateways.BootcampRepository {

    private final ReactiveMongoTemplate mongoTemplate;
    private final ObjectMapper mapper;

    public BootcampMongoRepositoryAdapter(BootcampMongoRepository repository, ObjectMapper mapper, ReactiveMongoTemplate mongoTemplate) {
        super(repository, mapper, d -> mapper.mapBuilder(d, Bootcamp.BootcampBuilder.class).build());
        this.mongoTemplate = mongoTemplate;
        this.mapper = mapper;
    }

    @Override
    public reactor.core.publisher.Mono<Bootcamp> guardar(Bootcamp bootcamp) {
        return save(bootcamp);
    }

    @Override
    public Mono<Bootcamp> agregarPersona(String bootcampId, PersonaInfo persona) {
        PersonaDocument personaDocument = mapper.map(persona, PersonaDocument.class);
        
        Query query = new Query(Criteria.where("id").is(bootcampId));
        Update update = new Update()
                .push("personas", personaDocument)
                .inc("cantPersonasInscritas", 1);

        return mongoTemplate.updateFirst(query, update, BootcampDocument.class)
                .flatMap(updateResult -> {
                    if (updateResult.getModifiedCount() > 0) {
                        return repository.findById(bootcampId)
                                .map(this::toEntity);
                    }
                    return Mono.error(new RuntimeException("Bootcamp no encontrado con ID: " + bootcampId));
                });
    }
}


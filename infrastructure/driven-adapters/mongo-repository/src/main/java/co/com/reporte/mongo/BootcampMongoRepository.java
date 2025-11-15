package co.com.reporte.mongo;

import co.com.reporte.mongo.document.BootcampDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface BootcampMongoRepository extends ReactiveMongoRepository<BootcampDocument, String> {
}


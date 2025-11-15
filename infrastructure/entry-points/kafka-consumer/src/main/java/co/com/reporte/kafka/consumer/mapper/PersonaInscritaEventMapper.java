package co.com.reporte.kafka.consumer.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.Builder;
import lombok.extern.log4j.Log4j2;

import java.util.Map;

@Log4j2
public class PersonaInscritaEventMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static PersonaInscritaEventData toEventData(String json) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            
            return PersonaInscritaEventData.builder()
                    .bootcampId((String) eventMap.get("bootcampId"))
                    .personaId(((Number) eventMap.get("personaId")).longValue())
                    .nombre((String) eventMap.get("nombre"))
                    .correo((String) eventMap.get("correo"))
                    .build();
        } catch (Exception e) {
            log.error("Error al mapear evento de inscripción: {}", json, e);
            throw new RuntimeException("Error al mapear evento de inscripción", e);
        }
    }

    @Data
    @Builder
    public static class PersonaInscritaEventData {
        private String bootcampId;
        private Long personaId;
        private String nombre;
        private String correo;
    }
}


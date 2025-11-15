package co.com.reporte.kafka.consumer.mapper;

import co.com.reporte.model.bootcamp.Bootcamp;
import co.com.reporte.model.bootcamp.CapacidadInfo;
import co.com.reporte.model.bootcamp.PersonaInfo;
import co.com.reporte.model.bootcamp.TecnologiaInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.log4j.Log4j2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Log4j2
public class BootcampEventMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @SuppressWarnings("unchecked")
    public static Bootcamp toBootcamp(String json) {
        try {
            Map<String, Object> eventMap = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            
            List<CapacidadInfo> capacidades = mapCapacidades((List<Map<String, Object>>) eventMap.get("capacidades"));
            List<TecnologiaInfo> tecnologias = mapTecnologias((List<Map<String, Object>>) eventMap.get("tecnologias"));
            List<PersonaInfo> personas = mapPersonas((List<Map<String, Object>>) eventMap.get("personas"));
            
            LocalDate fechaInicio = parseFechaInicio(eventMap.get("fechaInicio"));
            
            return Bootcamp.builder()
                    .id((String) eventMap.get("id"))
                    .nombre((String) eventMap.get("nombre"))
                    .descripcion((String) eventMap.get("descripcion"))
                    .fechaInicio(fechaInicio)
                    .duracionSemanas((Integer) eventMap.get("duracionSemanas"))
                    .capacidades(capacidades)
                    .tecnologias(tecnologias)
                    .cantCapacidades((Integer) eventMap.get("cantCapacidades"))
                    .cantTecnologias((Integer) eventMap.get("cantTecnologias"))
                    .cantPersonasInscritas((Integer) eventMap.get("cantPersonasInscritas"))
                    .personas(personas)
                    .build();
        } catch (Exception e) {
            log.error("Error al mapear evento a Bootcamp: {}", json, e);
            throw new RuntimeException("Error al mapear evento de bootcamp", e);
        }
    }

    private static LocalDate parseFechaInicio(Object fechaInicioObj) {
        if (fechaInicioObj == null) {
            return null;
        }
        
        if (fechaInicioObj instanceof List) {
            List<?> fechaList = (List<?>) fechaInicioObj;
            if (fechaList.size() >= 3) {
                int year = ((Number) fechaList.get(0)).intValue();
                int month = ((Number) fechaList.get(1)).intValue();
                int day = ((Number) fechaList.get(2)).intValue();
                return LocalDate.of(year, month, day);
            }
        }
        
        return objectMapper.convertValue(fechaInicioObj, LocalDate.class);
    }

    private static List<CapacidadInfo> mapCapacidades(List<Map<String, Object>> capacidadesMap) {
        if (capacidadesMap == null) {
            return new ArrayList<>();
        }
        return capacidadesMap.stream()
                .map(cap -> CapacidadInfo.builder()
                        .id(((Number) cap.get("id")).longValue())
                        .nombre((String) cap.get("nombre"))
                        .build())
                .toList();
    }

    private static List<TecnologiaInfo> mapTecnologias(List<Map<String, Object>> tecnologiasMap) {
        if (tecnologiasMap == null) {
            return new ArrayList<>();
        }
        return tecnologiasMap.stream()
                .map(tech -> TecnologiaInfo.builder()
                        .id(((Number) tech.get("id")).longValue())
                        .nombre((String) tech.get("nombre"))
                        .build())
                .toList();
    }

    private static List<PersonaInfo> mapPersonas(List<Map<String, Object>> personasMap) {
        if (personasMap == null) {
            return new ArrayList<>();
        }
        return personasMap.stream()
                .map(persona -> PersonaInfo.builder()
                        .id(((Number) persona.get("id")).longValue())
                        .nombre((String) persona.get("nombre"))
                        .build())
                .toList();
    }
}


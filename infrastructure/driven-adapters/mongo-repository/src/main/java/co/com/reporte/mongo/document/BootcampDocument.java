package co.com.reporte.mongo.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "bootcamps")
public class BootcampDocument {
    @Id
    private String id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private Integer duracionSemanas;
    
    private List<CapacidadDocument> capacidades;
    private List<TecnologiaDocument> tecnologias;
    
    private Integer cantCapacidades;
    private Integer cantTecnologias;
    private Integer cantPersonasInscritas;
    
    private List<PersonaDocument> personas;
}


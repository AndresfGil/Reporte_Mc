package co.com.reporte.model.bootcamp;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Bootcamp {
    private String id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private Integer duracionSemanas;
    
    private List<CapacidadInfo> capacidades;
    private List<TecnologiaInfo> tecnologias;
    
    private Integer cantCapacidades;
    private Integer cantTecnologias;
    private Integer cantPersonasInscritas;
    
    private List<PersonaInfo> personas;
}


package co.com.reporte.model.bootcamp;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class TecnologiaInfo {
    private Long id;
    private String nombre;
}


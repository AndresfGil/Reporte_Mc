package co.com.reporte.model.bootcamp;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class CapacidadInfo {
    private Long id;
    private String nombre;
}


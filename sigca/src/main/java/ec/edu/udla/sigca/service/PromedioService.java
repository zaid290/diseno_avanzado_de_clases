package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.repository.RegistroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REQUERIMIENTO 4 - Calculo de promedios historicos.
 * Promedio de los ultimos 30 dias por zona y contaminante, comparado con la OMS.
 */
@Service
public class PromedioService {

    private final RegistroRepository registroRepository;

    public PromedioService(RegistroRepository registroRepository) {
        this.registroRepository = registroRepository;
    }

    /**
     * Promedio del contaminante en la zona durante los ultimos 30 dias.
     * Devuelve 0 si la zona no tiene mediciones en ese periodo.
     */
    public double promedio30dias(String zonaId, Contaminante contaminante) {
        LocalDateTime hasta = LocalDateTime.now();
        LocalDateTime desde = hasta.minusDays(30);

        List<RegistroContaminacion> registros =
                registroRepository.findByZonaIdAndFechaHoraBetween(zonaId, desde, hasta);

        if (registros.isEmpty()) {
            return 0.0;
        }

        double suma = 0.0;
        for (RegistroContaminacion r : registros) {
            suma += r.valorDe(contaminante);
        }
        return suma / registros.size();
    }

    /** true si el promedio de 30 dias supera el limite OMS del contaminante. */
    public boolean superaPromedioOMS(String zonaId, Contaminante contaminante) {
        return promedio30dias(zonaId, contaminante) > contaminante.getLimiteOMS();
    }
}

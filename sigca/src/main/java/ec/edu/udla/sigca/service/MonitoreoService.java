package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.repository.RegistroRepository;
import org.springframework.stereotype.Service;

/**
 * REQUERIMIENTO 1 - Monitoreo de contaminacion actual.
 * Lee el nivel actual de una zona y lo compara con los limites aceptables.
 */
@Service
public class MonitoreoService {

    private final RegistroRepository registroRepository;

    public MonitoreoService(RegistroRepository registroRepository) {
        this.registroRepository = registroRepository;
    }

    /** Ultima medicion registrada de la zona (puede ser null si la zona no tiene datos). */
    public RegistroContaminacion nivelActual(String zonaId) {
        return registroRepository.findTopByZonaIdOrderByFechaHoraDesc(zonaId);
    }

    /** true si el valor del contaminante en ese registro supera el limite OMS. */
    public boolean superaLimite(RegistroContaminacion registro, Contaminante contaminante) {
        if (registro == null) {
            return false; // sin datos no podemos afirmar que se supere
        }
        return registro.valorDe(contaminante) > contaminante.getLimiteOMS();
    }

    /** true si el registro supera el limite de AL MENOS un contaminante. */
    public boolean superaAlgunLimite(RegistroContaminacion registro) {
        if (registro == null) {
            return false;
        }
        for (Contaminante c : Contaminante.values()) {
            if (superaLimite(registro, c)) {
                return true;
            }
        }
        return false;
    }
}

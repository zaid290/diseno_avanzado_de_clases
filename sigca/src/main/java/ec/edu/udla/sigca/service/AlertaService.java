package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Alerta;
import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.NivelAlerta;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * REQUERIMIENTO 3 - Alertas preventivas.
 * Genera alertas cuando el nivel ACTUAL o el PREVISTO (24h) superan los limites.
 * Clasifica la severidad: PRECAUCION si supera el limite,
 * CRITICO si lo supera por encima de un factor.
 */
@Service
public class AlertaService {

    /** A partir de limite * este factor, la alerta pasa de PRECAUCION a CRITICO. */
    private static final double FACTOR_CRITICO = 1.5;

    private final MonitoreoService monitoreoService;
    private final PrediccionService prediccionService;

    public AlertaService(MonitoreoService monitoreoService,
                         PrediccionService prediccionService) {
        this.monitoreoService = monitoreoService;
        this.prediccionService = prediccionService;
    }

    /**
     * Evalua la zona y devuelve la lista de alertas detectadas
     * (vacia si todo esta dentro de limites).
     */
    public List<Alerta> evaluar(String zonaId) {
        List<Alerta> alertas = new ArrayList<>();

        RegistroContaminacion actual = monitoreoService.nivelActual(zonaId);
        RegistroContaminacion prevista = prediccionService.predecir24h(zonaId);

        for (Contaminante c : Contaminante.values()) {
            if (actual != null) {
                agregarSiSupera(alertas, zonaId, c, actual.valorDe(c),
                        "actual", actual.getFechaHora());
            }
            if (prevista != null) {
                agregarSiSupera(alertas, zonaId, c, prevista.valorDe(c),
                        "previsto 24h", prevista.getFechaHora());
            }
        }
        return alertas;
    }

    /** Crea una alerta y la agrega a la lista solo si el valor supera el limite. */
    private void agregarSiSupera(List<Alerta> alertas, String zonaId, Contaminante c,
                                 double valor, String contexto, LocalDateTime momento) {
        double limite = c.getLimiteOMS();
        if (valor <= limite) {
            return; // dentro de limite: no hay alerta
        }

        NivelAlerta nivel = (valor > limite * FACTOR_CRITICO)
                ? NivelAlerta.CRITICO
                : NivelAlerta.PRECAUCION;

        String mensaje = String.format("%s (%s): %.1f %s supera el limite OMS de %.1f",
                c.getEtiqueta(), contexto, valor, c.getUnidad(), limite);

        alertas.add(new Alerta(c, zonaId, nivel, valor, limite, momento, mensaje));
    }
}

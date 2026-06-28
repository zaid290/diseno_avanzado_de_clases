package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.DatosClimaticos;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.repository.RegistroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REQUERIMIENTO 2 - Prediccion de niveles futuros (proximas 24h).
 *
 * Modelo simple y defendible (no es machine learning):
 *   prediccion = promedio_reciente * factor_climatico
 *
 * - promedio_reciente: media de los ultimos DIAS_BASE registros de la zona.
 * - factor_climatico: el viento dispersa los contaminantes (factor < 1),
 *   la calma los concentra (factor > 1).
 *
 * Justifica esta eleccion en el informe (apartado de seleccion de la solucion).
 */
@Service
public class PrediccionService {

    private static final int DIAS_BASE = 7;          // ventana reciente para la tendencia
    private static final double FACTOR_VIENTO_ALTO = 0.85; // viento dispersa
    private static final double FACTOR_VIENTO_BAJO = 1.15; // calma concentra

    private final RegistroRepository registroRepository;

    public PrediccionService(RegistroRepository registroRepository) {
        this.registroRepository = registroRepository;
    }

    /**
     * Devuelve un registro estimado para dentro de 24h en la zona dada,
     * o null si la zona no tiene historico.
     */
    public RegistroContaminacion predecir24h(String zonaId) {
        List<RegistroContaminacion> historico =
                registroRepository.findByZonaIdOrderByFechaHoraDesc(zonaId);

        if (historico.isEmpty()) {
            return null;
        }

        // Tomamos los ultimos DIAS_BASE registros (los mas recientes vienen primero)
        List<RegistroContaminacion> base = historico.stream().limit(DIAS_BASE).toList();

        DatosClimaticos climaActual = historico.get(0).getClima();
        double factor = factorClima(climaActual);

        return new RegistroContaminacion(
                zonaId,
                LocalDateTime.now().plusHours(24),
                promedio(base, Contaminante.CO2) * factor,
                promedio(base, Contaminante.SO2) * factor,
                promedio(base, Contaminante.NO2) * factor,
                promedio(base, Contaminante.PM25) * factor,
                climaActual
        );
    }

    /** Media de un contaminante sobre una lista de registros. */
    private double promedio(List<RegistroContaminacion> registros, Contaminante c) {
        if (registros.isEmpty()) {
            return 0.0;
        }
        double suma = 0.0;
        for (RegistroContaminacion r : registros) {
            suma += r.valorDe(c);
        }
        return suma / registros.size();
    }

    /** Ajuste segun el viento: alto dispersa, bajo concentra. */
    private double factorClima(DatosClimaticos clima) {
        if (clima == null) {
            return 1.0;
        }
        double viento = clima.getVelocidadViento();
        if (viento >= 20) {
            return FACTOR_VIENTO_ALTO;
        }
        if (viento <= 5) {
            return FACTOR_VIENTO_BAJO;
        }
        return 1.0;
    }
}

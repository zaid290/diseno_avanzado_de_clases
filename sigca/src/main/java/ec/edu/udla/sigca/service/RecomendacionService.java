package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Alerta;
import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.NivelAlerta;
import ec.edu.udla.sigca.model.Recomendacion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * REQUERIMIENTO 5 - Generacion de recomendaciones.
 * Traduce las alertas en medidas de mitigacion concretas, considerando
 * factores ambientales, sociales y de salud publica. La severidad de la
 * medida depende del nivel de la alerta (CRITICO -> medida mas fuerte).
 */
@Service
public class RecomendacionService {

    /**
     * Genera una recomendacion por cada contaminante afectado en cada zona.
     * Evita duplicados cuando un mismo contaminante dispara varias alertas
     * (por ejemplo, actual y prevista) tomando una sola medida por contaminante.
     */
    public List<Recomendacion> generar(List<Alerta> alertas) {
        List<Recomendacion> recomendaciones = new ArrayList<>();
        Set<String> yaTratado = new HashSet<>();

        for (Alerta a : alertas) {
            String clave = a.getZonaId() + "|" + a.getContaminante();
            if (!yaTratado.add(clave)) {
                continue; // ya hay una recomendacion para este contaminante en esta zona
            }
            recomendaciones.add(crear(a));
        }
        return recomendaciones;
    }

    /** Decide la medida y su justificacion segun el contaminante y la severidad. */
    private Recomendacion crear(Alerta a) {
        Contaminante c = a.getContaminante();
        boolean critico = a.getNivel() == NivelAlerta.CRITICO;

        String medida;
        String justificacion;

        switch (c) {
            case NO2 -> {
                medida = critico
                        ? "Restriccion vehicular total en la zona (ampliar pico y placa)"
                        : "Incentivar transporte publico y reducir la circulacion vehicular";
                justificacion = "El NO2 proviene principalmente del trafico vehicular. "
                        + "Reducir la circulacion baja la exposicion de peatones y residentes.";
            }
            case PM25 -> {
                medida = critico
                        ? "Suspender actividades al aire libre y clases de educacion fisica"
                        : "Recomendar uso de mascarilla a grupos vulnerables al aire libre";
                justificacion = "El PM2.5 penetra en las vias respiratorias y afecta sobre todo "
                        + "a ninos, adultos mayores y personas con afecciones respiratorias.";
            }
            case SO2 -> {
                medida = critico
                        ? "Cierre temporal de industrias emisoras en la zona"
                        : "Controlar la calidad del combustible y las emisiones industriales";
                justificacion = "El SO2 se asocia a la quema de combustibles fosiles e industrias. "
                        + "Controlar la fuente reduce la irritacion respiratoria en la poblacion.";
            }
            case CO2 -> {
                medida = critico
                        ? "Plan de reduccion de emisiones: trafico e industria"
                        : "Promover movilidad sostenible y eficiencia energetica";
                justificacion = "Niveles altos de CO2 reflejan trafico e industria intensos. "
                        + "Medidas de movilidad sostenible mejoran la calidad del aire a mediano plazo.";
            }
            default -> {
                medida = "Monitorear la zona y reevaluar";
                justificacion = "Contaminante por encima del limite OMS.";
            }
        }

        return new Recomendacion(a.getZonaId(), medida, justificacion);
    }
}

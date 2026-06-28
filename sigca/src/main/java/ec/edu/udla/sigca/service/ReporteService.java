package ec.edu.udla.sigca.service;

import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.ZonaRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * REQUERIMIENTO 6 - Exportacion de datos.
 * Genera un reporte CSV con, por cada zona y contaminante:
 * nivel actual, promedio de 30 dias, prediccion a 24h y limite OMS.
 * Se entrega como descarga desde la interfaz.
 */
@Service
public class ReporteService {

    private final ZonaRepository zonaRepository;
    private final MonitoreoService monitoreoService;
    private final PromedioService promedioService;
    private final PrediccionService prediccionService;

    public ReporteService(ZonaRepository zonaRepository,
                          MonitoreoService monitoreoService,
                          PromedioService promedioService,
                          PrediccionService prediccionService) {
        this.zonaRepository = zonaRepository;
        this.monitoreoService = monitoreoService;
        this.promedioService = promedioService;
        this.prediccionService = prediccionService;
    }

    /**
     * Construye el reporte de todas las zonas como bytes de un CSV.
     * Usa punto decimal (Locale.US) para no chocar con la coma separadora.
     */
    public byte[] exportarTodas() {
        StringBuilder sb = new StringBuilder();
        sb.append("Zona;Contaminante;Actual;Promedio30d;Prediccion24h;LimiteOMS;Unidad\n");

        for (Zona z : zonaRepository.findAll()) {
            RegistroContaminacion actual = monitoreoService.nivelActual(z.getId());
            RegistroContaminacion prediccion = prediccionService.predecir24h(z.getId());

            for (Contaminante c : Contaminante.values()) {
                double valActual = (actual != null) ? actual.valorDe(c) : 0.0;
                double promedio = promedioService.promedio30dias(z.getId(), c);
                double pred = (prediccion != null) ? prediccion.valorDe(c) : 0.0;

                sb.append(String.format(Locale.US, "%s;%.2f;%.2f;%.2f;%.2f;%s%n",
                        escapar(z.getNombre()) + ";" + c.getEtiqueta(),
                        valActual,
                        promedio,
                        pred,
                        c.getLimiteOMS(),
                        c.getUnidad()));
            }
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Encierra entre comillas si el texto contiene el separador. */
    private String escapar(String texto) {
        if (texto != null && texto.contains(";")) {
            return "\"" + texto + "\"";
        }
        return texto;
    }
}

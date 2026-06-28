package ec.edu.udla.sigca;

import ec.edu.udla.sigca.model.DatosClimaticos;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.RegistroRepository;
import ec.edu.udla.sigca.repository.ZonaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

/**
 * Carga datos simulados PERO realistas para Quito.
 *
 * Cada zona tiene un perfil base segun su caracter (trafico, residencial,
 * industrial). Sobre esa base se genera la serie de 30 dias con:
 *   - una tendencia suave (random walk acotado), no ruido puro,
 *   - menos contaminacion los fines de semana (menos trafico),
 *   - clima tipico de Quito (temperatura templada, humedad alta).
 *
 * NOTA: solo carga estos datos la PRIMERA vez, cuando la base esta vacia.
 * No borra nada: las zonas y mediciones que registres manualmente quedan
 * guardadas de forma permanente en MongoDB y se conservan entre reinicios.
 *
 * Valores de referencia tomados del orden de magnitud real de Quito
 * (PM2.5 y NO2 a menudo cerca del limite OMS; SO2 bajo; CO2 ambiental).
 */
@Component
public class DataLoader implements CommandLineRunner {

    /** Perfil base de una zona: medias plausibles de cada contaminante. */
    private record Perfil(String nombre, double lat, double lon, double poblacion,
                          double co2, double so2, double no2, double pm25) {}

    private final List<Perfil> perfiles = List.of(
            // Centro: trafico denso -> NO2 y PM2.5 altos
            new Perfil("Centro Historico", -0.2202, -78.5125, 45000, 480, 10, 28, 16),
            // Comercial/parque: trafico moderado
            new Perfil("La Carolina",      -0.1807, -78.4828, 38000, 450,  8, 22, 13),
            // Residencial en valle: mejor aire
            new Perfil("Cumbaya",          -0.2050, -78.4280, 31000, 430,  6, 16, 10),
            // Sur, trafico + industria: los mas altos
            new Perfil("El Recreo",        -0.2500, -78.5200, 52000, 510, 14, 30, 18),
            // Norte periferico: industrial moderado
            new Perfil("Carapungo",        -0.1000, -78.4500, 60000, 460,  9, 20, 14)
    );

    private final ZonaRepository zonaRepository;
    private final RegistroRepository registroRepository;
    private final Random random = new Random();

    public DataLoader(ZonaRepository zonaRepository, RegistroRepository registroRepository) {
        this.zonaRepository = zonaRepository;
        this.registroRepository = registroRepository;
    }

    @Override
    public void run(String... args) {
        // Solo carga los datos de ejemplo la PRIMERA vez (base vacia).
        // Nunca borra: las zonas y mediciones que registres a mano quedan permanentes.
        if (zonaRepository.count() > 0) {
            return;
        }

        for (Perfil p : perfiles) {
            Zona zona = zonaRepository.save(
                    new Zona(p.nombre(), p.lat(), p.lon(), p.poblacion()));

            // Factores que evolucionan suavemente dia a dia (random walk)
            double fCo2 = 1.0, fSo2 = 1.0, fNo2 = 1.0, fPm = 1.0;

            for (int dia = 30; dia >= 0; dia--) {
                LocalDateTime fecha = LocalDateTime.now().minusDays(dia);

                // Menos trafico el fin de semana
                DayOfWeek d = fecha.getDayOfWeek();
                double finde = (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) ? 0.82 : 1.0;

                // Paso del random walk (tendencia suave acotada)
                fCo2 = acotar(fCo2 + paso(), 0.85, 1.20);
                fSo2 = acotar(fSo2 + paso(), 0.80, 1.30);
                fNo2 = acotar(fNo2 + paso(), 0.80, 1.30);
                fPm  = acotar(fPm  + paso(), 0.80, 1.35);

                RegistroContaminacion r = new RegistroContaminacion(
                        zona.getId(),
                        fecha,
                        p.co2()  * fCo2 * finde * ruido(),
                        p.so2()  * fSo2 * finde * ruido(),
                        p.no2()  * fNo2 * finde * ruido(),
                        p.pm25() * fPm  * finde * ruido(),
                        climaQuito());
                registroRepository.save(r);
            }
        }
    }

    /** Paso pequeno del random walk: entre -0.04 y +0.04. */
    private double paso() {
        return (random.nextDouble() - 0.5) * 0.08;
    }

    /** Ruido diario leve: factor entre 0.93 y 1.07. */
    private double ruido() {
        return 1.0 + (random.nextDouble() - 0.5) * 0.14;
    }

    private double acotar(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Clima tipico de Quito: templado, humedo, viento moderado. */
    private DatosClimaticos climaQuito() {
        double temp = acotar(14 + (random.nextDouble() - 0.5) * 8, 8, 22);
        double humedad = acotar(70 + (random.nextDouble() - 0.5) * 30, 40, 95);
        double viento = acotar(8 + random.nextDouble() * 10, 2, 20);
        return new DatosClimaticos(temp, viento, humedad);
    }
}

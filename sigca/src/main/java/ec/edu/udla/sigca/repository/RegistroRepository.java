package ec.edu.udla.sigca.repository;

import ec.edu.udla.sigca.model.RegistroContaminacion;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CRUD + consultas para la coleccion "registros".
 * Spring deriva la query del nombre del metodo: no escribes la consulta.
 */
public interface RegistroRepository extends MongoRepository<RegistroContaminacion, String> {

    /** Mediciones de una zona dentro de un rango de fechas (para promedios e historicos). */
    List<RegistroContaminacion> findByZonaIdAndFechaHoraBetween(
            String zonaId, LocalDateTime desde, LocalDateTime hasta);

    /** La medicion mas reciente de una zona (para el "nivel actual"). */
    RegistroContaminacion findTopByZonaIdOrderByFechaHoraDesc(String zonaId);

    /** Todas las mediciones de una zona, mas recientes primero. */
    List<RegistroContaminacion> findByZonaIdOrderByFechaHoraDesc(String zonaId);
}

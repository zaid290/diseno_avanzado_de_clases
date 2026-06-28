package ec.edu.udla.sigca.repository;

import ec.edu.udla.sigca.model.Zona;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * CRUD automatico para la coleccion "zonas".
 * Spring genera la implementacion en tiempo de ejecucion: no escribes codigo aqui.
 * Ya tienes gratis: findAll(), findById(), save(), deleteById(), count(), etc.
 */
public interface ZonaRepository extends MongoRepository<Zona, String> {

    Zona findByNombre(String nombre);
}

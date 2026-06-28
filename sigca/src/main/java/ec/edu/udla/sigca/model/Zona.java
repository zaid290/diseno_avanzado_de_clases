package ec.edu.udla.sigca.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Una zona de la ciudad bajo monitoreo (minimo 5 segun el caso).
 * Coleccion "zonas" en MongoDB.
 *
 * Las mediciones NO se guardan aqui: van en la coleccion aparte
 * RegistroContaminacion, referenciadas por zonaId (decision de diseno
 * para evitar documentos que crecen sin limite).
 */
@Document(collection = "zonas")
public class Zona {

    @Id
    private String id;
    private String nombre;
    private double latitud;
    private double longitud;
    private double poblacionEstimada;

    public Zona() {
    }

    public Zona(String nombre, double latitud, double longitud, double poblacionEstimada) {
        this.nombre = nombre;
        this.latitud = latitud;
        this.longitud = longitud;
        this.poblacionEstimada = poblacionEstimada;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public double getPoblacionEstimada() { return poblacionEstimada; }
    public void setPoblacionEstimada(double poblacionEstimada) { this.poblacionEstimada = poblacionEstimada; }
}

package ec.edu.udla.sigca.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Una medicion de contaminacion en una zona y momento dados.
 * Coleccion "registros" en MongoDB.
 *
 * Se referencia a la zona por zonaId (no se embebe la Zona).
 * DatosClimaticos SI va embebido porque pertenece a esta medicion.
 */
@Document(collection = "registros")
public class RegistroContaminacion {

    @Id
    private String id;

    @Indexed // acelera las consultas por zona (promedios, historicos)
    private String zonaId;

    private LocalDateTime fechaHora;

    private double co2;
    private double so2;
    private double no2;
    private double pm25;

    private DatosClimaticos clima;

    public RegistroContaminacion() {
    }

    public RegistroContaminacion(String zonaId, LocalDateTime fechaHora,
                                 double co2, double so2, double no2, double pm25,
                                 DatosClimaticos clima) {
        this.zonaId = zonaId;
        this.fechaHora = fechaHora;
        this.co2 = co2;
        this.so2 = so2;
        this.no2 = no2;
        this.pm25 = pm25;
        this.clima = clima;
    }

    /**
     * Devuelve el valor del contaminante indicado. Util para no repetir if/switch
     * en los servicios de calculo.
     */
    public double valorDe(Contaminante c) {
        return switch (c) {
            case CO2 -> co2;
            case SO2 -> so2;
            case NO2 -> no2;
            case PM25 -> pm25;
        };
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getZonaId() { return zonaId; }
    public void setZonaId(String zonaId) { this.zonaId = zonaId; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public double getCo2() { return co2; }
    public void setCo2(double co2) { this.co2 = co2; }

    public double getSo2() { return so2; }
    public void setSo2(double so2) { this.so2 = so2; }

    public double getNo2() { return no2; }
    public void setNo2(double no2) { this.no2 = no2; }

    public double getPm25() { return pm25; }
    public void setPm25(double pm25) { this.pm25 = pm25; }

    public DatosClimaticos getClima() { return clima; }
    public void setClima(DatosClimaticos clima) { this.clima = clima; }
}

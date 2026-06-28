package ec.edu.udla.sigca.model;

/**
 * Medida de mitigacion sugerida para una zona en funcion de sus alertas.
 */
public class Recomendacion {

    private String zonaId;
    private String medida;          // ej. "Restringir trafico vehicular"
    private String justificacion;   // por que se sugiere

    public Recomendacion(String zonaId, String medida, String justificacion) {
        this.zonaId = zonaId;
        this.medida = medida;
        this.justificacion = justificacion;
    }

    public String getZonaId() { return zonaId; }
    public String getMedida() { return medida; }
    public String getJustificacion() { return justificacion; }
}

package ec.edu.udla.sigca.model;

/**
 * Contaminantes monitoreados y su limite de referencia.
 *
 * Valores de media 24h de las Guias Mundiales de Calidad del Aire de la OMS (2021):
 *   PM2.5 -> 15 ug/m3   (media 24h)
 *   NO2   -> 25 ug/m3   (media 24h)
 *   SO2   -> 40 ug/m3   (media 24h)
 * Fuente: WHO global air quality guidelines, 2021.
 *   https://www.who.int/publications/i/item/9789240034228
 *
 * IMPORTANTE sobre el CO2: la OMS NO define un limite sanitario de calidad del
 * aire exterior para CO2 (sus guias cubren PM, O3, NO2, SO2 y CO -monoxido-).
 * El caso pide incluir CO2, asi que se usa 1000 ppm como referencia de calidad
 * de aire interior / ventilacion (valor de uso comun), no como guia OMS.
 * Documentar esta distincion en el informe.
 */
public enum Contaminante {
    CO2("CO2", "ppm", 1000.0),      // referencia de ventilacion (NO es guia OMS)
    SO2("SO2", "ug/m3", 40.0),      // OMS 2021, media 24h
    NO2("NO2", "ug/m3", 25.0),      // OMS 2021, media 24h
    PM25("PM2.5", "ug/m3", 15.0);   // OMS 2021, media 24h

    private final String etiqueta;
    private final String unidad;
    private final double limiteOMS;

    Contaminante(String etiqueta, String unidad, double limiteOMS) {
        this.etiqueta = etiqueta;
        this.unidad = unidad;
        this.limiteOMS = limiteOMS;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getUnidad() { return unidad; }
    public double getLimiteOMS() { return limiteOMS; }
}

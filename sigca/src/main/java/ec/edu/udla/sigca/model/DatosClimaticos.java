package ec.edu.udla.sigca.model;

/**
 * Datos climaticos de una medicion puntual.
 * NO es una coleccion propia: va EMBEBIDO dentro de RegistroContaminacion
 * porque es 1-a-1 con la medicion y nunca se consulta por separado.
 */
public class DatosClimaticos {

    private double temperatura;       // grados Celsius
    private double velocidadViento;   // km/h
    private double humedad;           // porcentaje 0-100

    public DatosClimaticos() {
    }

    public DatosClimaticos(double temperatura, double velocidadViento, double humedad) {
        this.temperatura = temperatura;
        this.velocidadViento = velocidadViento;
        this.humedad = humedad;
    }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }

    public double getVelocidadViento() { return velocidadViento; }
    public void setVelocidadViento(double velocidadViento) { this.velocidadViento = velocidadViento; }

    public double getHumedad() { return humedad; }
    public void setHumedad(double humedad) { this.humedad = humedad; }
}

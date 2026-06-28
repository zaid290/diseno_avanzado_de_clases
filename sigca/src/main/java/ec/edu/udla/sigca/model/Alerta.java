package ec.edu.udla.sigca.model;

import java.time.LocalDateTime;

/**
 * Resultado de evaluar una medicion contra los limites.
 * Es un objeto de negocio que devuelven los servicios; no es una coleccion
 * (a menos que quieras guardar el historial de alertas, entonces anota @Document).
 */
public class Alerta {

    private Contaminante contaminante;
    private String zonaId;
    private NivelAlerta nivel;
    private double valorMedido;
    private double limite;
    private LocalDateTime momento;
    private String mensaje;

    public Alerta(Contaminante contaminante, String zonaId, NivelAlerta nivel,
                  double valorMedido, double limite, LocalDateTime momento, String mensaje) {
        this.contaminante = contaminante;
        this.zonaId = zonaId;
        this.nivel = nivel;
        this.valorMedido = valorMedido;
        this.limite = limite;
        this.momento = momento;
        this.mensaje = mensaje;
    }

    public Contaminante getContaminante() { return contaminante; }
    public String getZonaId() { return zonaId; }
    public NivelAlerta getNivel() { return nivel; }
    public double getValorMedido() { return valorMedido; }
    public double getLimite() { return limite; }
    public LocalDateTime getMomento() { return momento; }
    public String getMensaje() { return mensaje; }
}

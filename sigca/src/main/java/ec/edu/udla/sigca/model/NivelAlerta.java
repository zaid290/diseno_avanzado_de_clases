package ec.edu.udla.sigca.model;

/**
 * Severidad de una alerta segun cuanto se supera el limite.
 */
public enum NivelAlerta {
    NORMAL,       // dentro de limites
    PRECAUCION,   // cercano o ligeramente por encima del limite
    CRITICO       // supera el limite de forma significativa
}

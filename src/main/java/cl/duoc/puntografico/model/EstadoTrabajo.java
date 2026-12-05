package cl.duoc.puntografico.model;

/**
 * Lista cerrada ordenada de estados de un trabajo de impresión (C6).
 * Todo trabajo nuevo se registra en el primer estado (En espera).
 */
public enum EstadoTrabajo {
    EN_ESPERA("En espera"),
    EN_PRODUCCION("En producción"),
    TERMINADO("Terminado"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoTrabajo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Indica si el trabajo ya alcanzó el estado final del flujo. */
    public boolean esUltimo() {
        return this == ENTREGADO;
    }

    /** Devuelve el siguiente estado dentro del orden definido. */
    public EstadoTrabajo siguiente() {
        EstadoTrabajo[] valores = values();
        int indice = ordinal();
        if (indice >= valores.length - 1) {
            throw new IllegalStateException("El trabajo ya se encuentra en el último estado: Entregado.");
        }
        return valores[indice + 1];
    }

    /** Convierte la etiqueta textual al enum correspondiente validando la lista cerrada. */
    public static EstadoTrabajo desdeEtiqueta(String texto) {
        if (texto == null) {
            throw new IllegalArgumentException(
                    "Seleccione un estado válido: En espera, En producción, Terminado o Entregado.");
        }
        for (EstadoTrabajo estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(texto.trim())) {
                return estado;
            }
        }
        throw new IllegalArgumentException(
                "Seleccione un estado válido: En espera, En producción, Terminado o Entregado.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}

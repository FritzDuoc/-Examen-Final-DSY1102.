package cl.duoc.puntografico.model;

/**
 * Trabajo de poleras estampadas (prefijo POL). Implementa Personalizable (C3).
 * Regla de cálculo: $5.000 por unidad, más $1.000 (mediano) o $2.000 (grande).
 */
public class Polera extends TrabajoImpresion implements Personalizable {
    private int cantidad;
    private String tamanoEstampado;
    private String personalizacion;

    public Polera() {
    }

    public Polera(String codigo, String descripcion, int diasPlazo, EstadoTrabajo estado,
                  Cliente cliente, int cantidad, String tamanoEstampado, String personalizacion) {
        super(codigo, descripcion, diasPlazo, estado, cliente);
        this.cantidad = cantidad;
        this.tamanoEstampado = tamanoEstampado;
        this.personalizacion = personalizacion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getTamanoEstampado() {
        return tamanoEstampado;
    }

    public void setTamanoEstampado(String tamanoEstampado) {
        this.tamanoEstampado = tamanoEstampado;
    }

    public String getPersonalizacion() {
        return personalizacion;
    }

    public void setPersonalizacion(String personalizacion) {
        this.personalizacion = personalizacion;
    }

    @Override
    public double calcularPrecio() {
        double precioUnitario = 5000.0;
        if ("mediano".equalsIgnoreCase(tamanoEstampado)) {
            precioUnitario += 1000.0;
        } else if ("grande".equalsIgnoreCase(tamanoEstampado)) {
            precioUnitario += 2000.0;
        }
        return cantidad * precioUnitario;
    }

    @Override
    public String getTipo() {
        return "Polera";
    }

    @Override
    public String detallePersonalizacion() {
        String detalle = (personalizacion == null || personalizacion.isBlank()) ? "Estándar" : personalizacion;
        return cantidad + " poleras (" + tamanoEstampado + ") · Diseño: " + detalle;
    }
}

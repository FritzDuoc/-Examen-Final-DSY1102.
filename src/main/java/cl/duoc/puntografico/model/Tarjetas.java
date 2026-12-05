package cl.duoc.puntografico.model;

/**
 * Trabajo de tarjetas de presentación (prefijo TAR).
 * Regla de cálculo: $50 por unidad, más $10 por unidad si el papel es opalina.
 */
public class Tarjetas extends TrabajoImpresion implements Personalizable {
    private int cantidad;
    private String papel;
    private String personalizacion;

    public Tarjetas() {
    }

    public Tarjetas(String codigo, String descripcion, int diasPlazo, EstadoTrabajo estado,
                    Cliente cliente, int cantidad, String papel, String personalizacion) {
        super(codigo, descripcion, diasPlazo, estado, cliente);
        this.cantidad = cantidad;
        this.papel = papel;
        this.personalizacion = personalizacion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public String getPapel() {
        return papel;
    }

    public void setPapel(String papel) {
        this.papel = papel;
    }

    public String getPersonalizacion() {
        return personalizacion;
    }

    public void setPersonalizacion(String personalizacion) {
        this.personalizacion = personalizacion;
    }

    @Override
    public double calcularPrecio() {
        double precioUnitario = 50.0;
        if ("opalina".equalsIgnoreCase(papel)) {
            precioUnitario += 10.0;
        }
        return cantidad * precioUnitario;
    }

    @Override
    public String getTipo() {
        return "Tarjetas";
    }

    @Override
    public String detallePersonalizacion() {
        String detalle = (personalizacion == null || personalizacion.isBlank()) ? "Estándar" : personalizacion;
        return cantidad + " tarjetas en " + papel + " · Diseño: " + detalle;
    }
}

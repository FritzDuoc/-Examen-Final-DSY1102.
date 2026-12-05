package cl.duoc.puntografico.model;

/**
 * Clase abstracta base para todos los trabajos de impresión de PuntoGráfico (C1, C2).
 */
public abstract class TrabajoImpresion {
    private String codigo;
    private String descripcion;
    private int diasPlazo;
    private EstadoTrabajo estado;
    private Cliente cliente;

    protected TrabajoImpresion() {
        this.estado = EstadoTrabajo.EN_ESPERA;
    }

    /** Constructor sobrecargado para trabajos nuevos que inician en En espera. */
    protected TrabajoImpresion(String codigo, String descripcion, int diasPlazo, Cliente cliente) {
        this(codigo, descripcion, diasPlazo, EstadoTrabajo.EN_ESPERA, cliente);
    }

    /** Constructor completo con estado explícito. */
    protected TrabajoImpresion(String codigo, String descripcion, int diasPlazo, EstadoTrabajo estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.diasPlazo = diasPlazo;
        this.estado = estado == null ? EstadoTrabajo.EN_ESPERA : estado;
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getDiasPlazo() {
        return diasPlazo;
    }

    public void setDiasPlazo(int diasPlazo) {
        this.diasPlazo = diasPlazo;
    }

    public EstadoTrabajo getEstado() {
        return estado;
    }

    public void setEstado(EstadoTrabajo estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    /** Calcula el precio total del trabajo según la regla propia de cada subclase (C2). */
    public abstract double calcularPrecio();

    /** Retorna el nombre del tipo de trabajo para persistencia y visualización. */
    public abstract String getTipo();

    /** Entrega un resumen legible usando el contrato Personalizable cuando corresponde. */
    public String getResumenEspecificacion() {
        if (this instanceof Personalizable personalizable) {
            return personalizable.detallePersonalizacion();
        }
        return "Diseño estándar sin personalización adicional";
    }
}

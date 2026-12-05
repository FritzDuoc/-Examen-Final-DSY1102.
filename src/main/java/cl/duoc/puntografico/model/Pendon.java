package cl.duoc.puntografico.model;

/**
 * Trabajo de pendón publicitario (prefijo PEN). No implementa Personalizable (C3).
 * Regla de cálculo: $12.000 por metro cuadrado (ancho * alto).
 */
public class Pendon extends TrabajoImpresion {
    private double anchoMetros;
    private double altoMetros;

    public Pendon() {
    }

    public Pendon(String codigo, String descripcion, int diasPlazo, EstadoTrabajo estado,
                  Cliente cliente, double anchoMetros, double altoMetros) {
        super(codigo, descripcion, diasPlazo, estado, cliente);
        this.anchoMetros = anchoMetros;
        this.altoMetros = altoMetros;
    }

    public double getAnchoMetros() {
        return anchoMetros;
    }

    public void setAnchoMetros(double anchoMetros) {
        this.anchoMetros = anchoMetros;
    }

    public double getAltoMetros() {
        return altoMetros;
    }

    public void setAltoMetros(double altoMetros) {
        this.altoMetros = altoMetros;
    }

    @Override
    public double calcularPrecio() {
        double metrosCuadrados = anchoMetros * altoMetros;
        return metrosCuadrados * 12000.0;
    }

    @Override
    public String getTipo() {
        return "Pendón";
    }
}

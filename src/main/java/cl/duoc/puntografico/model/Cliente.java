package cl.duoc.puntografico.model;

import java.util.Objects;

/**
 * Entidad relacionada (C4): representa a un cliente ficticio asociado a uno o más trabajos.
 */
public class Cliente {
    private int id;
    private String nombreEmpresa;
    private String telefono;
    private String correo;

    public Cliente() {
    }

    /** Constructor para registrar un nuevo cliente antes de obtener su ID autogenerado. */
    public Cliente(String nombreEmpresa, String telefono, String correo) {
        this.nombreEmpresa = nombreEmpresa;
        this.telefono = telefono;
        this.correo = correo;
    }

    /** Constructor completo para mapear un cliente recuperado desde base de datos. */
    public Cliente(int id, String nombreEmpresa, String telefono, String correo) {
        this(nombreEmpresa, telefono, correo);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return nombreEmpresa + " (" + telefono + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente cliente)) return false;
        return id == cliente.id && Objects.equals(correo, cliente.correo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, correo);
    }
}

package cl.duoc.puntografico.dao;

import cl.duoc.puntografico.conexion.Conexion;
import cl.duoc.puntografico.model.Cliente;
import cl.duoc.puntografico.model.EstadoTrabajo;
import cl.duoc.puntografico.model.Pendon;
import cl.duoc.puntografico.model.Polera;
import cl.duoc.puntografico.model.Tarjetas;
import cl.duoc.puntografico.model.TrabajoImpresion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de TrabajoDao usando sentencias parametrizadas y mapeo polimórfico.
 */
public class TrabajoDaoImpl implements TrabajoDao {

    @Override
    public boolean guardar(TrabajoImpresion trabajo) {
        String sql = """
                INSERT INTO trabajo_impresion
                (codigo, tipo, estado, cliente_id, descripcion, dias_plazo,
                 cantidad, papel, personalizacion, ancho_metros, alto_metros, tamano_estampado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trabajo.getCodigo());
            ps.setString(2, trabajo.getTipo());
            ps.setString(3, trabajo.getEstado().getEtiqueta());
            ps.setInt(4, trabajo.getCliente().getId());
            ps.setString(5, trabajo.getDescripcion());
            ps.setInt(6, trabajo.getDiasPlazo());
            asignarParametrosPorTipo(ps, trabajo, 7);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("El código ingresado ya existe; ingrese un código único.");
            }
            throw new IllegalStateException("No se pudo guardar el trabajo de impresión.", e);
        }
    }

    @Override
    public List<TrabajoImpresion> listar() {
        String sql = """
                SELECT t.codigo, t.tipo, t.estado, t.descripcion, t.dias_plazo,
                       t.cantidad, t.papel, t.personalizacion, t.ancho_metros, t.alto_metros, t.tamano_estampado,
                       c.id AS c_id, c.nombre_empresa, c.telefono, c.correo
                FROM trabajo_impresion t
                INNER JOIN cliente c ON c.id = t.cliente_id
                ORDER BY t.codigo
                """;
        List<TrabajoImpresion> trabajos = new ArrayList<>();
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                trabajos.add(mapearTrabajo(rs));
            }
            return trabajos;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cargar la lista de trabajos.", e);
        }
    }

    @Override
    public boolean actualizar(TrabajoImpresion trabajo) {
        String sql = """
                UPDATE trabajo_impresion
                SET tipo = ?, estado = ?, cliente_id = ?, descripcion = ?, dias_plazo = ?,
                    cantidad = ?, papel = ?, personalizacion = ?, ancho_metros = ?, alto_metros = ?, tamano_estampado = ?
                WHERE codigo = ?
                """;
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trabajo.getTipo());
            ps.setString(2, trabajo.getEstado().getEtiqueta());
            ps.setInt(3, trabajo.getCliente().getId());
            ps.setString(4, trabajo.getDescripcion());
            ps.setInt(5, trabajo.getDiasPlazo());
            asignarParametrosPorTipo(ps, trabajo, 6);
            ps.setString(12, trabajo.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el trabajo.", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM trabajo_impresion WHERE codigo = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el trabajo.", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT 1 FROM trabajo_impresion WHERE codigo = ? LIMIT 1";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al verificar el código.", e);
        }
    }

    @Override
    public int contarPorCliente(int clienteId) {
        String sql = "SELECT COUNT(*) FROM trabajo_impresion WHERE cliente_id = ?";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al contar trabajos por cliente.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM trabajo_impresion WHERE tipo = ? AND estado <> 'Entregado'";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al contar capacidad activa por tipo.", e);
        }
    }

    /** Asigna las columnas específicas de cada subtipo partiendo del índice inicial dado. */
    private void asignarParametrosPorTipo(PreparedStatement ps, TrabajoImpresion trabajo, int offset)
            throws SQLException {
        if (trabajo instanceof Tarjetas tarjetas) {
            ps.setInt(offset, tarjetas.getCantidad());
            ps.setString(offset + 1, tarjetas.getPapel());
            ps.setString(offset + 2, tarjetas.getPersonalizacion());
            ps.setNull(offset + 3, Types.DOUBLE);
            ps.setNull(offset + 4, Types.DOUBLE);
            ps.setNull(offset + 5, Types.VARCHAR);
        } else if (trabajo instanceof Pendon pendon) {
            ps.setNull(offset, Types.INTEGER);
            ps.setNull(offset + 1, Types.VARCHAR);
            ps.setNull(offset + 2, Types.VARCHAR);
            ps.setDouble(offset + 3, pendon.getAnchoMetros());
            ps.setDouble(offset + 4, pendon.getAltoMetros());
            ps.setNull(offset + 5, Types.VARCHAR);
        } else if (trabajo instanceof Polera polera) {
            ps.setInt(offset, polera.getCantidad());
            ps.setNull(offset + 1, Types.VARCHAR);
            ps.setString(offset + 2, polera.getPersonalizacion());
            ps.setNull(offset + 3, Types.DOUBLE);
            ps.setNull(offset + 4, Types.DOUBLE);
            ps.setString(offset + 5, polera.getTamanoEstampado());
        } else {
            throw new IllegalArgumentException("Tipo de trabajo desconocido.");
        }
    }

    private TrabajoImpresion mapearTrabajo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getInt("c_id"),
                rs.getString("nombre_empresa"),
                rs.getString("telefono"),
                rs.getString("correo")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        EstadoTrabajo estado = EstadoTrabajo.desdeEtiqueta(rs.getString("estado"));
        String descripcion = rs.getString("descripcion");
        int diasPlazo = rs.getInt("dias_plazo");

        return switch (tipo) {
            case "Tarjetas" -> new Tarjetas(
                    codigo, descripcion, diasPlazo, estado, cliente,
                    rs.getInt("cantidad"), rs.getString("papel"), rs.getString("personalizacion"));
            case "Pendón" -> new Pendon(
                    codigo, descripcion, diasPlazo, estado, cliente,
                    rs.getDouble("ancho_metros"), rs.getDouble("alto_metros"));
            case "Polera" -> new Polera(
                    codigo, descripcion, diasPlazo, estado, cliente,
                    rs.getInt("cantidad"), rs.getString("tamano_estampado"), rs.getString("personalizacion"));
            default -> throw new IllegalStateException("Tipo no soportado en base de datos: " + tipo);
        };
    }
}

package cl.duoc.puntografico.dao;

import cl.duoc.puntografico.conexion.Conexion;
import cl.duoc.puntografico.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de ClienteDao con sentencias SQL parametrizadas.
 */
public class ClienteDaoImpl implements ClienteDao {

    @Override
    public Cliente guardar(Cliente cliente) {
        String sql = "INSERT INTO cliente (nombre_empresa, telefono, correo) VALUES (?, ?, ?)";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombreEmpresa());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se pudo registrar el cliente en la base de datos.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                }
            }
            return cliente;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con ese correo electrónico.");
            }
            throw new IllegalStateException("Error al guardar el cliente en la base de datos.", e);
        }
    }

    @Override
    public List<Cliente> listar() {
        String sql = "SELECT id, nombre_empresa, telefono, correo FROM cliente ORDER BY nombre_empresa";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre_empresa"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron cargar los clientes desde la base de datos.", e);
        }
    }

    @Override
    public boolean existeCorreo(String correo) {
        String sql = "SELECT 1 FROM cliente WHERE LOWER(correo) = LOWER(?) LIMIT 1";
        try (Connection conn = Conexion.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al verificar el correo del cliente.", e);
        }
    }
}

package cl.duoc.puntografico.dao;

import cl.duoc.puntografico.model.Cliente;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad Cliente.
 */
public interface ClienteDao {
    Cliente guardar(Cliente cliente);
    List<Cliente> listar();
    boolean existeCorreo(String correo);
}

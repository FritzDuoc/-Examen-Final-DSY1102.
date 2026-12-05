package cl.duoc.puntografico.repository;

import cl.duoc.puntografico.dao.ClienteDao;
import cl.duoc.puntografico.model.Cliente;
import java.util.List;

/**
 * Repositorio de clientes desacoplado mediante la interfaz ClienteDao.
 */
public class ClienteRepository {
    private final ClienteDao dao;

    public ClienteRepository(ClienteDao dao) {
        this.dao = dao;
    }

    public Cliente guardar(Cliente cliente) {
        return dao.guardar(cliente);
    }

    public List<Cliente> listar() {
        return dao.listar();
    }

    public boolean existeCorreo(String correo) {
        return dao.existeCorreo(correo);
    }
}

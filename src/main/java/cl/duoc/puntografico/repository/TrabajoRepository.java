package cl.duoc.puntografico.repository;

import cl.duoc.puntografico.dao.TrabajoDao;
import cl.duoc.puntografico.model.TrabajoImpresion;
import java.util.List;

/**
 * Repositorio de trabajos desacoplado mediante la interfaz TrabajoDao.
 */
public class TrabajoRepository {
    private final TrabajoDao dao;

    public TrabajoRepository(TrabajoDao dao) {
        this.dao = dao;
    }

    public boolean guardar(TrabajoImpresion trabajo) {
        return dao.guardar(trabajo);
    }

    public List<TrabajoImpresion> listar() {
        return dao.listar();
    }

    public boolean actualizar(TrabajoImpresion trabajo) {
        return dao.actualizar(trabajo);
    }

    public boolean eliminar(String codigo) {
        return dao.eliminar(codigo);
    }

    public boolean existeCodigo(String codigo) {
        return dao.existeCodigo(codigo);
    }

    public int contarPorCliente(int clienteId) {
        return dao.contarPorCliente(clienteId);
    }

    public int contarActivosPorTipo(String tipo) {
        return dao.contarActivosPorTipo(tipo);
    }
}

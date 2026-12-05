package cl.duoc.puntografico.dao;

import cl.duoc.puntografico.model.TrabajoImpresion;
import java.util.List;

/**
 * Contrato de acceso a datos para los trabajos de impresión.
 */
public interface TrabajoDao {
    boolean guardar(TrabajoImpresion trabajo);
    List<TrabajoImpresion> listar();
    boolean actualizar(TrabajoImpresion trabajo);
    boolean eliminar(String codigo);
    boolean existeCodigo(String codigo);
    int contarPorCliente(int clienteId);
    int contarActivosPorTipo(String tipo);
}

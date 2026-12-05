package cl.duoc.puntografico.service;

import cl.duoc.puntografico.model.Cliente;
import cl.duoc.puntografico.model.EstadoTrabajo;
import cl.duoc.puntografico.model.Pendon;
import cl.duoc.puntografico.model.Polera;
import cl.duoc.puntografico.model.Tarjetas;
import cl.duoc.puntografico.model.TrabajoImpresion;
import cl.duoc.puntografico.repository.ClienteRepository;
import cl.duoc.puntografico.repository.TrabajoRepository;
import java.util.List;

/**
 * Servicio de negocio encargado de validar las reglas de PuntoGráfico (C5, C6, C7)
 * y coordinar las operaciones sobre los repositorios.
 */
public class PuntoGraficoService {
    private final TrabajoRepository trabajoRepo;
    private final ClienteRepository clienteRepo;

    public PuntoGraficoService(TrabajoRepository trabajoRepo, ClienteRepository clienteRepo) {
        this.trabajoRepo = trabajoRepo;
        this.clienteRepo = clienteRepo;
    }

    public List<TrabajoImpresion> listarTrabajos() {
        return trabajoRepo.listar();
    }

    public List<Cliente> listarClientes() {
        return clienteRepo.listar();
    }

    /** Sobrecarga de búsqueda por criterio general (código o datos del cliente). */
    public List<TrabajoImpresion> buscarTrabajos(String criterio) {
        return buscarTrabajos(criterio, "Todos");
    }

    /** Sobrecarga de búsqueda combinando criterio y filtro por tipo. */
    public List<TrabajoImpresion> buscarTrabajos(String criterio, String tipoFiltro) {
        String q = criterio == null ? "" : criterio.trim().toLowerCase();
        return trabajoRepo.listar().stream()
                .filter(t -> tipoFiltro == null
                        || "Todos".equalsIgnoreCase(tipoFiltro)
                        || t.getTipo().equalsIgnoreCase(tipoFiltro))
                .filter(t -> q.isEmpty()
                        || t.getCodigo().toLowerCase().contains(q)
                        || t.getCliente().getNombreEmpresa().toLowerCase().contains(q)
                        || t.getCliente().getCorreo().toLowerCase().contains(q)
                        || t.getCliente().getTelefono().contains(q))
                .toList();
    }

    /** Valida y registra un nuevo cliente ficticio (C4, C7). */
    public Cliente registrarCliente(String nombreEmpresa, String telefono, String correo) {
        if (nombreEmpresa == null || nombreEmpresa.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre o empresa del cliente es obligatorio.");
        }
        String tel = telefono == null ? "" : telefono.trim();
        if (!tel.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono del cliente debe tener exactamente 9 dígitos numéricos.");
        }
        String mail = correo == null ? "" : correo.trim();
        if (mail.isEmpty() || !mail.contains("@")) {
            throw new IllegalArgumentException("Ingrese un correo electrónico válido que contenga @.");
        }
        return clienteRepo.guardar(new Cliente(nombreEmpresa.trim(), tel, mail));
    }

    /** Valida datos comunes, específicos y unicidad de código antes de guardar un trabajo. */
    public void registrarTrabajo(String codigo, String tipo, String descripcion, String plazoTxt,
                                 Cliente cliente, String cantidadTxt, String papel, String personalizacion,
                                 String anchoTxt, String altoTxt, String tamanoEstampado) {
        TrabajoImpresion trabajo = validarYConstruir(
                codigo, tipo, descripcion, plazoTxt, EstadoTrabajo.EN_ESPERA.getEtiqueta(),
                cliente, cantidadTxt, papel, personalizacion, anchoTxt, altoTxt, tamanoEstampado
        );
        if (trabajoRepo.existeCodigo(trabajo.getCodigo())) {
            throw new IllegalArgumentException("El código ingresado ya existe; ingrese un código único.");
        }
        // Punto de extensión para validar la regla adicional sorteada (R2 o R3) una vez asignada.
        if (!trabajoRepo.guardar(trabajo)) {
            throw new IllegalStateException("No se pudo registrar el trabajo en la base de datos.");
        }
    }

    /** Valida y actualiza un trabajo existente manteniendo inmutable su código. */
    public void actualizarTrabajo(String codigoOriginal, String tipo, String descripcion, String plazoTxt,
                                  String estadoTxt, Cliente cliente, String cantidadTxt, String papel,
                                  String personalizacion, String anchoTxt, String altoTxt, String tamanoEstampado) {
        TrabajoImpresion trabajo = validarYConstruir(
                codigoOriginal, tipo, descripcion, plazoTxt, estadoTxt,
                cliente, cantidadTxt, papel, personalizacion, anchoTxt, altoTxt, tamanoEstampado
        );
        if (!trabajoRepo.actualizar(trabajo)) {
            throw new IllegalStateException("No se encontró el trabajo a actualizar.");
        }
    }

    /** Elimina un trabajo existente por su código único. */
    public void eliminarTrabajo(String codigo) {
        if (!trabajoRepo.eliminar(codigo)) {
            throw new IllegalStateException("No se pudo eliminar el trabajo seleccionado.");
        }
    }

    private TrabajoImpresion validarYConstruir(String codigo, String tipo, String descripcion, String plazoTxt,
                                               String estadoTxt, Cliente cliente, String cantidadTxt, String papel,
                                               String personalizacion, String anchoTxt, String altoTxt,
                                               String tamanoEstampado) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar o registrar un cliente para el trabajo.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del trabajo es obligatoria y no puede quedar vacía.");
        }
        if (tipo == null || (!tipo.equals("Tarjetas") && !tipo.equals("Pendón") && !tipo.equals("Polera"))) {
            throw new IllegalArgumentException("Seleccione un tipo de trabajo válido: Tarjetas, Pendón o Polera.");
        }

        String cod = codigo == null ? "" : codigo.trim().toUpperCase();
        String prefijo = switch (tipo) {
            case "Tarjetas" -> "TAR";
            case "Pendón" -> "PEN";
            default -> "POL";
        };
        if (!cod.matches(prefijo + "-\\d{3}")) {
            throw new IllegalArgumentException(
                    "El código debe seguir el formato TAR-000, PEN-000 o POL-000 según el tipo seleccionado.");
        }

        int diasPlazo;
        try {
            diasPlazo = Integer.parseInt(plazoTxt == null ? "" : plazoTxt.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los días de plazo deben estar entre 1 y 30.");
        }
        if (diasPlazo < 1 || diasPlazo > 30) {
            throw new IllegalArgumentException("Los días de plazo deben estar entre 1 y 30.");
        }

        EstadoTrabajo estado = EstadoTrabajo.desdeEtiqueta(estadoTxt);

        if ("Tarjetas".equals(tipo)) {
            int cantidad;
            try {
                cantidad = Integer.parseInt(cantidadTxt == null ? "" : cantidadTxt.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La cantidad de tarjetas debe estar entre 100 y 5.000.");
            }
            if (cantidad < 100 || cantidad > 5000) {
                throw new IllegalArgumentException("La cantidad de tarjetas debe estar entre 100 y 5.000.");
            }
            if (papel == null || (!papel.equalsIgnoreCase("opalina") && !papel.equalsIgnoreCase("kraft"))) {
                throw new IllegalArgumentException("Seleccione un papel válido: opalina o kraft.");
            }
            return new Tarjetas(cod, descripcion.trim(), diasPlazo, estado, cliente, cantidad,
                    papel.toLowerCase(), personalizacion == null ? "" : personalizacion.trim());
        }

        if ("Pendón".equals(tipo)) {
            double ancho;
            double alto;
            try {
                ancho = Double.parseDouble((anchoTxt == null ? "" : anchoTxt.trim()).replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El ancho del pendón debe estar entre 0,5 y 3,0 metros.");
            }
            if (ancho < 0.5 || ancho > 3.0) {
                throw new IllegalArgumentException("El ancho del pendón debe estar entre 0,5 y 3,0 metros.");
            }
            try {
                alto = Double.parseDouble((altoTxt == null ? "" : altoTxt.trim()).replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El alto del pendón debe estar entre 0,5 y 5,0 metros.");
            }
            if (alto < 0.5 || alto > 5.0) {
                throw new IllegalArgumentException("El alto del pendón debe estar entre 0,5 y 5,0 metros.");
            }
            return new Pendon(cod, descripcion.trim(), diasPlazo, estado, cliente, ancho, alto);
        }

        int cantidadPolera;
        try {
            cantidadPolera = Integer.parseInt(cantidadTxt == null ? "" : cantidadTxt.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad de poleras debe estar entre 1 y 100.");
        }
        if (cantidadPolera < 1 || cantidadPolera > 100) {
            throw new IllegalArgumentException("La cantidad de poleras debe estar entre 1 y 100.");
        }
        if (tamanoEstampado == null || (!tamanoEstampado.equalsIgnoreCase("pequeño")
                && !tamanoEstampado.equalsIgnoreCase("mediano")
                && !tamanoEstampado.equalsIgnoreCase("grande"))) {
            throw new IllegalArgumentException(
                    "Seleccione un tamaño de estampado válido: pequeño, mediano o grande.");
        }
        return new Polera(cod, descripcion.trim(), diasPlazo, estado, cliente, cantidadPolera,
                tamanoEstampado.toLowerCase(), personalizacion == null ? "" : personalizacion.trim());
    }
}

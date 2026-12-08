package cl.duoc.puntografico.controller;

import cl.duoc.puntografico.model.TrabajoImpresion;
import cl.duoc.puntografico.service.PuntoGraficoService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    @FXML private TextField buscarField;
    @FXML private ComboBox<String> filtroTipoCombo;
    @FXML private TableView<TrabajoImpresion> trabajosTable;
    @FXML private TableColumn<TrabajoImpresion, String> codigoColumn, tipoColumn, clienteColumn, estadoColumn, detalleColumn;
    @FXML private TableColumn<TrabajoImpresion, String> precioColumn;
    @FXML private Button editarButton, eliminarButton;
    @FXML private Label cantidadLabel, totalLabel, mensajeLabel;

    private PuntoGraficoService service;
    private final ObservableList<TrabajoImpresion> trabajosBase = FXCollections.observableArrayList();
    private final FilteredList<TrabajoImpresion> trabajosFiltrados = new FilteredList<>(trabajosBase, t -> true);
    private final NumberFormat monedaCL = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    public void setService(PuntoGraficoService service) {
        this.service = service;
        recargarTabla();
    }

    @FXML
    private void initialize() {
        filtroTipoCombo.getItems().setAll("Todos", "Tarjetas", "Pendón", "Polera");
        filtroTipoCombo.setValue("Todos");

        codigoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCodigo()));
        tipoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTipo()));
        clienteColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCliente().getNombreEmpresa()));
        estadoColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado().getEtiqueta()));
        detalleColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getResumenEspecificacion()));
        precioColumn.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(monedaCL.format(c.getValue().calcularPrecio())));

        trabajosTable.setItems(trabajosFiltrados);

        var seleccion = trabajosTable.getSelectionModel().selectedItemProperty();
        editarButton.disableProperty().bind(seleccion.isNull());
        eliminarButton.disableProperty().bind(seleccion.isNull());

        buscarField.textProperty().addListener((obs, oldV, newV) -> aplicarFiltros());
        filtroTipoCombo.valueProperty().addListener((obs, oldV, newV) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = buscarField.getText() == null ? "" : buscarField.getText().trim().toLowerCase();
        String tipo = filtroTipoCombo.getValue();

        trabajosFiltrados.setPredicate(t -> {
            boolean coincideTipo = tipo == null || "Todos".equals(tipo) || t.getTipo().equalsIgnoreCase(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || t.getCodigo().toLowerCase().contains(texto)
                    || t.getCliente().getNombreEmpresa().toLowerCase().contains(texto)
                    || t.getCliente().getCorreo().toLowerCase().contains(texto)
                    || t.getCliente().getTelefono().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    @FXML
    private void nuevoTrabajo() {
        abrirFormulario(null);
    }

    @FXML
    private void editarTrabajo() {
        TrabajoImpresion seleccionado = trabajosTable.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void eliminarTrabajo() {
        TrabajoImpresion seleccionado = trabajosTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar el trabajo " + seleccionado.getCodigo() + "?");
        confirm.setContentText("Esta acción quitará el registro de la base de datos.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                service.eliminarTrabajo(seleccionado.getCodigo());
                recargarTabla();
                mensajeLabel.setText("Trabajo " + seleccionado.getCodigo() + " eliminado.");
            } catch (RuntimeException e) {
                mensajeLabel.setText(e.getMessage());
            }
        }
    }

    private void abrirFormulario(TrabajoImpresion trabajoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/puntografico/view/formulario-trabajo.fxml"));
            Parent root = loader.load();

            FormularioTrabajoController ctrl = loader.getController();
            ctrl.inicializarDatos(service, trabajoEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(trabajoEditar == null ? "Registrar Trabajo" : "Editar Trabajo " + trabajoEditar.getCodigo());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/puntografico/view/styles.css").toExternalForm());
            modal.setScene(scene);
            modal.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                recargarTabla();
                mensajeLabel.setText(trabajoEditar == null ? "Trabajo registrado correctamente." : "Cambios guardados.");
            }
        } catch (IOException e) {
            mensajeLabel.setText("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void recargarTabla() {
        try {
            trabajosBase.setAll(service.listarTrabajos());
            aplicarFiltros();
        } catch (RuntimeException e) {
            mensajeLabel.setText(e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int cantidad = trabajosFiltrados.size();
        double suma = trabajosFiltrados.stream().mapToDouble(TrabajoImpresion::calcularPrecio).sum();
        cantidadLabel.setText("Trabajos: " + cantidad);
        totalLabel.setText("Total: " + monedaCL.format(suma));
    }
}

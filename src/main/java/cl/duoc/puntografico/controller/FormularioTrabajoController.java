package cl.duoc.puntografico.controller;

import cl.duoc.puntografico.model.*;
import cl.duoc.puntografico.service.PuntoGraficoService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioTrabajoController {
    @FXML private TextField codigoField, descripcionField, plazoField;
    @FXML private ComboBox<String> tipoCombo, estadoCombo, papelCombo, tamanoEstampadoCombo;
    @FXML private ComboBox<Cliente> clienteCombo;
    @FXML private CheckBox nuevoClienteCheck;
    @FXML private GridPane nuevoClientePanel, tarjetasCampos, pendonCampos, poleraCampos;
    @FXML private TextField clienteNombreField, clienteTelefonoField, clienteCorreoField;
    @FXML private TextField cantidadTarjetasField, personalizacionTarjetasField;
    @FXML private TextField anchoPendonField, altoPendonField;
    @FXML private TextField cantidadPoleraField, personalizacionPoleraField;
    @FXML private Label mensajeErrorLabel;

    private PuntoGraficoService service;
    private TrabajoImpresion trabajoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    private void initialize() {
        tipoCombo.getItems().setAll("Tarjetas", "Pendón", "Polera");
        papelCombo.getItems().setAll("opalina", "kraft");
        tamanoEstampadoCombo.getItems().setAll("pequeño", "mediano", "grande");
        for (EstadoTrabajo est : EstadoTrabajo.values()) {
            estadoCombo.getItems().add(est.getEtiqueta());
        }

        // RF6: solo los campos propios del tipo elegido quedan visibles y habilitados
        var esTarjetas = tipoCombo.valueProperty().isEqualTo("Tarjetas");
        var esPendon = tipoCombo.valueProperty().isEqualTo("Pendón");
        var esPolera = tipoCombo.valueProperty().isEqualTo("Polera");

        tarjetasCampos.visibleProperty().bind(esTarjetas);
        tarjetasCampos.managedProperty().bind(esTarjetas);
        tarjetasCampos.disableProperty().bind(esTarjetas.not());

        pendonCampos.visibleProperty().bind(esPendon);
        pendonCampos.managedProperty().bind(esPendon);
        pendonCampos.disableProperty().bind(esPendon.not());

        poleraCampos.visibleProperty().bind(esPolera);
        poleraCampos.managedProperty().bind(esPolera);
        poleraCampos.disableProperty().bind(esPolera.not());

        nuevoClientePanel.visibleProperty().bind(nuevoClienteCheck.selectedProperty());
        nuevoClientePanel.managedProperty().bind(nuevoClienteCheck.selectedProperty());
        clienteCombo.disableProperty().bind(nuevoClienteCheck.selectedProperty());
    }

    public void inicializarDatos(PuntoGraficoService service, TrabajoImpresion trabajoEditar) {
        this.service = service;
        this.trabajoEnEdicion = trabajoEditar;
        clienteCombo.getItems().setAll(service.listarClientes());

        if (trabajoEditar == null) {
            estadoCombo.setValue(EstadoTrabajo.EN_ESPERA.getEtiqueta());
            estadoCombo.setDisable(true); // C6: todo registro inicia en En espera
        } else {
            codigoField.setText(trabajoEditar.getCodigo());
            codigoField.setDisable(true); // RF4 / C5: identificador inmutable al editar
            tipoCombo.setValue(trabajoEditar.getTipo());
            tipoCombo.setDisable(true);
            descripcionField.setText(trabajoEditar.getDescripcion());
            plazoField.setText(Integer.toString(trabajoEditar.getDiasPlazo()));
            estadoCombo.setValue(trabajoEditar.getEstado().getEtiqueta());

            clienteCombo.getItems().stream()
                    .filter(c -> c.getId() == trabajoEditar.getCliente().getId())
                    .findFirst()
                    .ifPresent(clienteCombo::setValue);

            if (trabajoEditar instanceof Tarjetas t) {
                cantidadTarjetasField.setText(Integer.toString(t.getCantidad()));
                papelCombo.setValue(t.getPapel());
                personalizacionTarjetasField.setText(t.getPersonalizacion());
            } else if (trabajoEditar instanceof Pendon p) {
                anchoPendonField.setText(Double.toString(p.getAnchoMetros()));
                altoPendonField.setText(Double.toString(p.getAltoMetros()));
            } else if (trabajoEditar instanceof Polera po) {
                cantidadPoleraField.setText(Integer.toString(po.getCantidad()));
                tamanoEstampadoCombo.setValue(po.getTamanoEstampado());
                personalizacionPoleraField.setText(po.getPersonalizacion());
            }
        }
    }

    @FXML
    private void guardar() {
        try {
            Cliente cliente = nuevoClienteCheck.isSelected()
                    ? service.registrarCliente(clienteNombreField.getText(), clienteTelefonoField.getText(), clienteCorreoField.getText())
                    : clienteCombo.getValue();

            String tipo = tipoCombo.getValue();
            String cantidad = "Tarjetas".equals(tipo) ? cantidadTarjetasField.getText() : cantidadPoleraField.getText();
            String pers = "Tarjetas".equals(tipo) ? personalizacionTarjetasField.getText() : personalizacionPoleraField.getText();

            if (trabajoEnEdicion == null) {
                service.registrarTrabajo(
                        codigoField.getText(), tipo, descripcionField.getText(), plazoField.getText(),
                        cliente, cantidad, papelCombo.getValue(), pers,
                        anchoPendonField.getText(), altoPendonField.getText(), tamanoEstampadoCombo.getValue()
                );
            } else {
                service.actualizarTrabajo(
                        trabajoEnEdicion.getCodigo(), tipo, descripcionField.getText(), plazoField.getText(),
                        estadoCombo.getValue(), cliente, cantidad, papelCombo.getValue(), pers,
                        anchoPendonField.getText(), altoPendonField.getText(), tamanoEstampadoCombo.getValue()
                );
            }
            guardadoExitoso = true;
            cerrarVentana();
        } catch (RuntimeException e) {
            mensajeErrorLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        ((Stage) codigoField.getScene().getWindow()).close();
    }
}

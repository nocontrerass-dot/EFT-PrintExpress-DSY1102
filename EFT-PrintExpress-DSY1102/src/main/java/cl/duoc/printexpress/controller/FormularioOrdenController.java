package cl.duoc.printexpress.controller;

import cl.duoc.printexpress.model.*;
import cl.duoc.printexpress.persistence.OrdenRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioOrdenController {
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoOrden;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbUrgencia;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private ComboBox<String> cmbTipoCliente;

    @FXML private VBox paneDocumento;
    @FXML private ComboBox<String> cmbTamanoPapel;
    @FXML private ComboBox<String> cmbTipoImpresion;

    @FXML private VBox panePendon;
    @FXML private TextField txtAnchoCm;
    @FXML private ComboBox<String> cmbMaterialLona;

    @FXML private VBox paneTarjeta;
    @FXML private ComboBox<String> cmbTipoAcabado;
    @FXML private CheckBox chkDobleCara;

    private OrdenRepository repository;
    private OrdenImpresion ordenEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipoOrden.setItems(FXCollections.observableArrayList("ImpresionDocumento", "PendonPublicitario", "TarjetaPresentacion"));
        cmbUrgencia.setItems(FXCollections.observableArrayList("Normal", "Urgente"));
        cmbEstado.setItems(FXCollections.observableArrayList(OrdenImpresion.ESTADOS_VALIDOS));
        cmbTipoCliente.setItems(FXCollections.observableArrayList("Particular", "Empresa"));

        cmbTamanoPapel.setItems(FXCollections.observableArrayList("Carta", "Oficio", "Doble Carta"));
        cmbTipoImpresion.setItems(FXCollections.observableArrayList("Blanco y Negro", "Color"));
        cmbMaterialLona.setItems(FXCollections.observableArrayList("PVC Mate", "PVC Brillante", "Tela Mesh"));
        cmbTipoAcabado.setItems(FXCollections.observableArrayList("Simple", "Laminado Mate", "Barniz UV"));

        cmbTipoOrden.valueProperty().addListener((obs, oldV, newV) -> actualizarPanelesSubtipo(newV));
    }

    public void inicializarDatos(OrdenRepository repository, OrdenImpresion ordenEdicion) {
        this.repository = repository;
        this.ordenEdicion = ordenEdicion;

        if (ordenEdicion == null) {
            cmbTipoOrden.setValue("ImpresionDocumento");
            cmbUrgencia.setValue("Normal");
            cmbEstado.setValue("Recibido");
            cmbEstado.setDisable(true);
            cmbTipoCliente.setValue("Particular");
            cmbTamanoPapel.setValue("Carta");
            cmbTipoImpresion.setValue("Blanco y Negro");
            cmbMaterialLona.setValue("PVC Mate");
            cmbTipoAcabado.setValue("Simple");
        } else {
            txtCodigo.setText(ordenEdicion.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipoOrden.setValue(ordenEdicion.getTipoOrden());
            cmbTipoOrden.setDisable(true);
            txtDescripcion.setText(ordenEdicion.getDescripcion());
            txtCantidad.setText(String.valueOf(ordenEdicion.getCantidadEjemplares()));
            cmbUrgencia.setValue(ordenEdicion.getUrgencia());
            cmbEstado.setValue(ordenEdicion.getEstado());
            cmbEstado.setDisable(false);

            Cliente c = ordenEdicion.getCliente();
            txtRutCliente.setText(c.getRut());
            txtRutCliente.setDisable(true);
            txtNombreCliente.setText(c.getNombreCompleto());
            txtTelefonoCliente.setText(c.getTelefono());
            cmbTipoCliente.setValue(c.getTipoCliente());

            if (ordenEdicion instanceof ImpresionDocumento d) {
                cmbTamanoPapel.setValue(d.getTamanoPapel());
                cmbTipoImpresion.setValue(d.getTipoImpresion());
            } else if (ordenEdicion instanceof PendonPublicitario p) {
                txtAnchoCm.setText(String.valueOf(p.getAnchoCm()));
                cmbMaterialLona.setValue(p.getMaterialLona());
            } else if (ordenEdicion instanceof TarjetaPresentacion t) {
                cmbTipoAcabado.setValue(t.getTipoAcabado());
                chkDobleCara.setSelected(t.isDobleCara());
            }
        }
    }

    private void actualizarPanelesSubtipo(String tipo) {
        boolean esDoc = "ImpresionDocumento".equals(tipo);
        boolean esPen = "PendonPublicitario".equals(tipo);
        boolean esTar = "TarjetaPresentacion".equals(tipo);

        paneDocumento.setVisible(esDoc); paneDocumento.setManaged(esDoc); paneDocumento.setDisable(!esDoc);
        panePendon.setVisible(esPen);    panePendon.setManaged(esPen);    panePendon.setDisable(!esPen);
        paneTarjeta.setVisible(esTar);   paneTarjeta.setManaged(esTar);   paneTarjeta.setDisable(!esTar);
    }

    @FXML
    private void handleBuscarCliente() {
        try {
            String rut = txtRutCliente.getText();
            if (rut == null || rut.isBlank()) return;
            repository.buscarClientePorRut(rut).ifPresentOrElse(c -> {
                txtNombreCliente.setText(c.getNombreCompleto());
                txtTelefonoCliente.setText(c.getTelefono());
                cmbTipoCliente.setValue(c.getTipoCliente());
            }, () -> mostrarError("Cliente no encontrado. Complete los datos para registrarlo automáticamente."));
        } catch (Exception e) {
            mostrarError("Error al consultar RUT: " + e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            Cliente cliente = new Cliente(
                txtRutCliente.getText(), txtNombreCliente.getText(),
                txtTelefonoCliente.getText(), cmbTipoCliente.getValue()
            );

            String tipo = cmbTipoOrden.getValue();
            OrdenImpresion orden = switch (tipo) {
                case "ImpresionDocumento" -> new ImpresionDocumento(
                    txtCodigo.getText(), txtDescripcion.getText(), cantidad,
                    cmbUrgencia.getValue(), cmbEstado.getValue(), cliente,
                    cmbTamanoPapel.getValue(), cmbTipoImpresion.getValue()
                );
                case "PendonPublicitario" -> new PendonPublicitario(
                    txtCodigo.getText(), txtDescripcion.getText(), cantidad,
                    cmbUrgencia.getValue(), cmbEstado.getValue(), cliente,
                    Integer.parseInt(txtAnchoCm.getText().trim()), cmbMaterialLona.getValue()
                );
                case "TarjetaPresentacion" -> new TarjetaPresentacion(
                    txtCodigo.getText(), txtDescripcion.getText(), cantidad,
                    cmbUrgencia.getValue(), cmbEstado.getValue(), cliente,
                    cmbTipoAcabado.getValue(), chkDobleCara.isSelected()
                );
                default -> throw new ValidacionNegocioException("Debe seleccionar un tipo de orden.");
            };

            if (ordenEdicion == null) {
                repository.registrarOrden(orden);
            } else {
                repository.actualizarOrden(orden);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Los campos numéricos (Cantidad de ejemplares / Ancho en cm) deben contener números enteros válidos.");
        } catch (ValidacionNegocioException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al guardar en base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    public boolean isGuardadoExitoso() { return guardadoExitoso; }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validación de Formulario");
        alert.setHeaderText("Corrija los siguientes datos:");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

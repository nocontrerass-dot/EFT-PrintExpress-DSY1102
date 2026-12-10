package cl.duoc.printexpress.controller;

import cl.duoc.printexpress.model.OrdenImpresion;
import cl.duoc.printexpress.persistence.OrdenDAOImpl;
import cl.duoc.printexpress.persistence.OrdenRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<OrdenImpresion> tblOrdenes;
    @FXML private TableColumn<OrdenImpresion, String> colCodigo;
    @FXML private TableColumn<OrdenImpresion, String> colTipo;
    @FXML private TableColumn<OrdenImpresion, String> colCliente;
    @FXML private TableColumn<OrdenImpresion, String> colDescripcion;
    @FXML private TableColumn<OrdenImpresion, String> colUrgencia;
    @FXML private TableColumn<OrdenImpresion, String> colEstado;
    @FXML private TableColumn<OrdenImpresion, String> colTotal;
    @FXML private Label lblTotalOrdenes;
    @FXML private Label lblSumaTotal;

    private OrdenRepository repository;
    private ObservableList<OrdenImpresion> listaMaestra;
    private FilteredList<OrdenImpresion> listaFiltrada;

    @FXML
    public void initialize() {
        repository = new OrdenRepository(new OrdenDAOImpl());
        listaMaestra = FXCollections.observableArrayList();
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);

        configurarColumnas();
        configurarFiltros();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoOrden()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().toString()));
        colDescripcion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescripcion()));
        colUrgencia.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUrgencia()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(
            String.format("$%,.0f", cell.getValue().calcularPrecioTotal())
        ));

        tblOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenImpresion item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("row-recibido", "row-diseno", "row-produccion", "row-entregado");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case "Recibido" -> getStyleClass().add("row-recibido");
                        case "En diseño" -> getStyleClass().add("row-diseno");
                        case "En producción" -> getStyleClass().add("row-produccion");
                        case "Entregado" -> getStyleClass().add("row-entregado");
                    }
                }
            }
        });

        tblOrdenes.setItems(listaFiltrada);
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
            "Todos", "ImpresionDocumento", "PendonPublicitario", "TarjetaPresentacion"
        ));
        cmbFiltroTipo.setValue("Todos");

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(orden -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) || orden.getTipoOrden().equals(tipoSeleccionado);
            boolean coincideTexto = texto.isEmpty()
                || orden.getCodigo().toLowerCase().contains(texto)
                || orden.getCliente().getRut().toLowerCase().contains(texto)
                || orden.getCliente().getNombreCompleto().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
        actualizarIndicadores();
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(repository.obtenerTodas());
            actualizarIndicadores();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión",
                "No se pudo conectar con la base de datos MySQL:\n" + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int cantidad = listaFiltrada.size();
        double suma = listaFiltrada.stream().mapToDouble(OrdenImpresion::calcularPrecioTotal).sum();
        lblTotalOrdenes.setText("Órdenes visibles: " + cantidad);
        lblSumaTotal.setText(String.format("Monto Total: $%,.0f", suma));
    }

    @FXML
    private void handleNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarOrden() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText("¿Eliminar orden " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Esta acción eliminará permanentemente la orden de la base de datos.");
        Optional<ButtonType> res = confirm.showAndWait();

        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerCotizacion() {
        OrdenImpresion seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una orden para ver su cotización.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Cotización", seleccionada.generarCotizacion());
    }

    private void abrirFormulario(OrdenImpresion ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/printexpress/view/FormularioOrdenView.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/printexpress/css/styles.css").toExternalForm());

            FormularioOrdenController ctrl = loader.getController();
            ctrl.inicializarDatos(repository, ordenAEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(ordenAEditar == null ? "Registrar Nueva Orden" : "Editar Orden " + ordenAEditar.getCodigo());
            modal.setScene(scene);
            modal.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

package cl.cleanexpress.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.time.LocalDate;

public class ApplicationController {

    @FXML private Label lblCupos;

    @FXML private TextField txtRut;
    @FXML private Button btnBuscarCliente;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;

    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<String> cmbSuciedad;

    @FXML private ComboBox<String> cmbTipoLavado;
    @FXML private VBox panelLavadoComun;
    @FXML private ComboBox<String> cmbTipoSecado;
    @FXML private CheckBox chkDoblado;

    @FXML private GridPane panelLavadoSeco;
    @FXML private ComboBox<String> cmbTipoPrenda;
    @FXML private Spinner<Integer> spnCantidadPiezas;

    @FXML private GridPane panelLavadoVolumen;
    @FXML private ComboBox<String> cmbTipoArticulo;
    @FXML private ComboBox<String> cmbTamano;

    @FXML private Label lblCostoTotal;
    @FXML private Button btnRegistrar;

    // --- Tabla y Seguimiento ---
    @FXML private TextField txtBuscarOrden;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<String[]> tblOrdenes;
    @FXML private TableColumn<String[], String> colCodigo;
    @FXML private TableColumn<String[], String> colCliente;
    @FXML private TableColumn<String[], String> colTipo;
    @FXML private TableColumn<String[], String> colCosto;
    @FXML private TableColumn<String[], String> colEstado;
    @FXML private TableColumn<String[], Void> colAcciones;

    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnSanitizar;
    @FXML private TextArea txtLogSanitizacion;

    @FXML
    public void initialize() {
        cargarComboBoxes();
        configurarCambioPaneles();
        configurarColumnaAcciones();
        cargarFilaDePrueba();
    }

    private void cargarFilaDePrueba() {

        colCodigo.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()[0]));
        colCliente.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()[1]));
        colTipo.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()[2]));
        colCosto.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()[3]));
        colEstado.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue()[4]));

        tblOrdenes.setItems(FXCollections.<String[]>observableArrayList(
                new String[]{"ORD-0145", "Juan Pérez", "Lavado Común", "$ 12.500", "Recibido"}
        ));
    }

    private void cargarComboBoxes() {

        cmbSuciedad.setItems(FXCollections.observableArrayList("Normal", "Alta", "Extrema"));
        cmbSuciedad.getSelectionModel().selectFirst();

        cmbTipoLavado.setItems(FXCollections.observableArrayList("Lavado Común", "Lavado en Seco", "Lavado de Volumen"));
        cmbTipoLavado.getSelectionModel().selectFirst();

        cmbTipoSecado.setItems(FXCollections.observableArrayList("Secadora a calor", "Secado al aire"));
        cmbTipoSecado.getSelectionModel().selectFirst();

        cmbTipoPrenda.setItems(FXCollections.observableArrayList("Traje", "Vestido de fiesta", "Abrigo", "Seda/Lana"));
        cmbTipoPrenda.getSelectionModel().selectFirst();
        spnCantidadPiezas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 15, 1));

        cmbTipoArticulo.setItems(FXCollections.observableArrayList("Plumón", "Cobertor", "Cortinas", "Alfombra pequeña"));
        cmbTipoArticulo.getSelectionModel().selectFirst();
        cmbTamano.setItems(FXCollections.observableArrayList("1 Plaza", "2 Plazas", "King"));
        cmbTamano.getSelectionModel().selectFirst();

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Recibido", "En proceso", "Listo para retiro", "Entregado"));
        cmbFiltroEstado.getSelectionModel().selectFirst();

        dpFecha.setValue(LocalDate.now());
    }

    private void configurarCambioPaneles() {
        cmbTipoLavado.setOnAction(e -> {
            String seleccion = cmbTipoLavado.getValue();

            boolean esComun = "Lavado Común".equals(seleccion);
            panelLavadoComun.setVisible(esComun);
            panelLavadoComun.setManaged(esComun);

            boolean esSeco = "Lavado en Seco".equals(seleccion);
            panelLavadoSeco.setVisible(esSeco);
            panelLavadoSeco.setManaged(esSeco);

            boolean esVolumen = "Lavado de Volumen".equals(seleccion);
            panelLavadoVolumen.setVisible(esVolumen);
            panelLavadoVolumen.setManaged(esVolumen);
        });
    }

    private void configurarColumnaAcciones() {
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnEditar = new Button();
            private final Button btnEliminar = new Button();
            private final HBox contenedor = new HBox(8, btnEditar, btnEliminar);

            {
                contenedor.setAlignment(Pos.CENTER);

                SVGPath iconActualizar = new SVGPath();
                iconActualizar.setContent("M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z");
                iconActualizar.setFill(Color.WHITE);
                iconActualizar.setScaleX(0.62);
                iconActualizar.setScaleY(0.62);
                btnEditar.setPrefSize(28, 26);
                btnEditar.setMinSize(28, 26);
                btnEditar.setMaxSize(28, 26);
                btnEditar.setGraphic(iconActualizar);
                btnEditar.setStyle("-fx-background-color: #27ae60; -fx-cursor: hand; -fx-padding: 4 6;");
                btnEditar.setTooltip(new Tooltip("Actualizar"));

                // ----------------------------------------------------

                SVGPath iconEliminar = new SVGPath();
                iconEliminar.setContent("M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z");
                iconEliminar.setFill(Color.WHITE);
                iconEliminar.setScaleX(0.75);
                iconEliminar.setScaleY(0.75);
                btnEliminar.setPrefSize(28, 26);
                btnEliminar.setMinSize(28, 26);
                btnEliminar.setMaxSize(28, 26);
                btnEliminar.setGraphic(iconEliminar);
                btnEliminar.setStyle("-fx-background-color: #e74c3c; -fx-cursor: hand; -fx-padding: 4 6;");
                btnEliminar.setTooltip(new Tooltip("Eliminar"));

                btnEditar.setOnAction(event -> {
                    // TODO: Conectar con SELECT / UPDATE de MySQL
                });

                btnEliminar.setOnAction(event -> {
                    // TODO: Conectar con DELETE de MySQL
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedor);
            }
        });
    }
}

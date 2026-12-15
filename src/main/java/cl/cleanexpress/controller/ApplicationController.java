package cl.cleanexpress.controller;

import cl.cleanexpress.dao.ClienteDAO;
import cl.cleanexpress.dao.OrdenLavadoDAO;
import cl.cleanexpress.model.*;
import cl.cleanexpress.model.enums.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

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
    private Button btnCancelarEdicion;

    // --- Tabla y Seguimiento ---
    @FXML private TextField txtBuscarOrden;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private TableView<OrdenLavado> tblOrdenes;
    @FXML private TableColumn<OrdenLavado, String> colCodigo;
    @FXML private TableColumn<OrdenLavado, String> colCliente;
    @FXML private TableColumn<OrdenLavado, String> colTipo;
    @FXML private TableColumn<OrdenLavado, String> colCosto;
    @FXML private TableColumn<OrdenLavado, String> colEstado;
    @FXML private TableColumn<OrdenLavado, Void> colAcciones;

    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnSanitizar;
    @FXML private TextArea txtLogSanitizacion;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final OrdenLavadoDAO ordenDAO = new OrdenLavadoDAO();
    private final ObservableList<OrdenLavado> listaOrdenes = FXCollections.observableArrayList();
    private OrdenLavado ordenEnEdicion = null;
    private FilteredList<OrdenLavado> ordenesFiltradas;
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        cargarComboBoxes();
        configurarBotonCancelar();
        configurarTabla();
        configurarCambioPaneles();
        configurarColumnaAcciones();
        configurarEventos();
        configurarCalculoEnVivo();
        cargarDatosDesdeBD();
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

        TextFormatter<Integer> formatter = new TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();
            return nuevoTexto.matches("\\d{0,2}") ? change : null;
        });
        spnCantidadPiezas.getEditor().setTextFormatter(formatter);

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

            recalcularCostoVistaPrevia();
        });
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(cell -> {
            OrdenLavado o = cell.getValue();
            String tipo = (o instanceof LavadoComun) ? "Lavado Común" :
                    (o instanceof LavadoSeco) ? "Lavado en Seco" : "Lavado de Volumen";
            return new SimpleStringProperty(tipo);
        });
        colCosto.setCellValueFactory(cell -> new SimpleStringProperty(formatoCLP.format(cell.getValue().calcularCostoTotal())));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(formatearEstado(cell.getValue().getEstado())));

        ordenesFiltradas = new FilteredList<>(listaOrdenes, p -> true);
        tblOrdenes.setItems(ordenesFiltradas);
    }

    private void configurarEventos() {
        btnBuscarCliente.setOnAction(e -> buscarCliente());
        btnRegistrar.setOnAction(e -> registrarOrden());
        btnAvanzarEstado.setOnAction(e -> avanzarEstadoSeleccionado());
        btnSanitizar.setOnAction(e -> sanitizarOrdenSeleccionada());

        txtBuscarOrden.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroEstado.setOnAction(e -> aplicarFiltros());
    }

    private void configurarCalculoEnVivo() {
        txtPeso.textProperty().addListener((obs, o, n) -> recalcularCostoVistaPrevia());
        cmbSuciedad.setOnAction(e -> recalcularCostoVistaPrevia());
        chkDoblado.setOnAction(e -> recalcularCostoVistaPrevia());
        cmbTipoPrenda.setOnAction(e -> recalcularCostoVistaPrevia());
        spnCantidadPiezas.valueProperty().addListener((obs, o, n) -> recalcularCostoVistaPrevia());
        cmbTipoArticulo.setOnAction(e -> recalcularCostoVistaPrevia());
        cmbTamano.setOnAction(e -> recalcularCostoVistaPrevia());

        spnCantidadPiezas.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                int val = Integer.parseInt(newVal.trim());
                if (val >= 1 && val <= 15) {
                    spnCantidadPiezas.getValueFactory().setValue(val);
                }
            } catch (NumberFormatException ignored) {
            }
            recalcularCostoVistaPrevia();
        });
    }

    private void recalcularCostoVistaPrevia() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
            Cliente dummy = new Cliente("11111111-1", "Preview", "912345678", null);
            OrdenLavado temp = construirOrdenDesdeFormulario(dummy, peso);
            lblCostoTotal.setText(formatoCLP.format(temp.calcularCostoTotal()));
        } catch (Exception ex) {
            lblCostoTotal.setText("$ 0");
        }
    }

    private void buscarCliente() {
        try {
            String rut = txtRut.getText();
            Cliente cliente = clienteDAO.buscarPorRut(rut);
            if (cliente != null) {
                txtNombre.setText(cliente.getNombreCompleto());
                txtTelefono.setText(cliente.getTelefono());
                txtDireccion.setText(cliente.getDireccion() != null ? cliente.getDireccion() : "");
                mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente encontrado", "Datos cargados para " + cliente.getNombreCompleto());
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "No encontrado", "No existe un cliente con ese RUT. Complete los datos para registrarlo.");
            }
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void registrarOrden() {
        try {
            Cliente cliente = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtDireccion.getText()
            );

            double peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
            OrdenLavado ordenFormulario = construirOrdenDesdeFormulario(cliente, peso);

            clienteDAO.guardarOActualizar(cliente);

            if (ordenEnEdicion == null) {
                ordenDAO.registrar(ordenFormulario);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden " + ordenFormulario.getCodigo() + " registrada correctamente.");
            } else {
                ordenFormulario.setEstado(ordenEnEdicion.getEstado()); // Mantiene su estado actual
                ordenDAO.actualizar(ordenFormulario);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualizada", "Orden " + ordenFormulario.getCodigo() + " actualizada correctamente.");
            }

            cmbFiltroEstado.getSelectionModel().select("Todos");
            cargarDatosDesdeBD();
            limpiarFormularioOrden();
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Dato inválido", "El peso debe ser un número válido (ej. 4.5).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de negocio", ex.getMessage());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", ex.getMessage());
        }
    }

    private OrdenLavado construirOrdenDesdeFormulario(Cliente cliente, double peso) {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        LocalDate fecha = dpFecha.getValue();

        NivelSuciedad suciedad = switch (cmbSuciedad.getValue()) {
            case "Alta" -> NivelSuciedad.ALTA;
            case "Extrema" -> NivelSuciedad.EXTREMA;
            default -> NivelSuciedad.NORMAL;
        };

        return switch (cmbTipoLavado.getValue()) {
            case "Lavado Común" -> {
                TipoSecado secado = "Secadora a calor".equals(cmbTipoSecado.getValue())
                        ? TipoSecado.SECADORA_A_CALOR : TipoSecado.SECADO_AL_AIRE;
                yield new LavadoComun(codigo, fecha, peso, suciedad, cliente, secado, chkDoblado.isSelected());
            }
            case "Lavado en Seco" -> {
                int piezas;
                try {
                    piezas = Integer.parseInt(spnCantidadPiezas.getEditor().getText().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("La cantidad de piezas debe ser un número entero entre 1 y 15.");
                }
                TipoPrenda prenda = switch (cmbTipoPrenda.getValue()) {
                    case "Vestido de fiesta" -> TipoPrenda.VESTIDO_DE_FIESTA;
                    case "Abrigo" -> TipoPrenda.ABRIGO;
                    case "Seda/Lana" -> TipoPrenda.SEDA_LANA;
                    default -> TipoPrenda.TRAJE;
                };
                yield new LavadoSeco(codigo, fecha, peso, suciedad, cliente, prenda, piezas);
            }
            case "Lavado de Volumen" -> {
                TipoArticulo articulo = switch (cmbTipoArticulo.getValue()) {
                    case "Cobertor" -> TipoArticulo.COBERTOR;
                    case "Cortinas" -> TipoArticulo.CORTINAS;
                    case "Alfombra pequeña" -> TipoArticulo.ALFOMBRA_PEQUENA;
                    default -> TipoArticulo.PLUMON;
                };
                Tamano tamano = switch (cmbTamano.getValue()) {
                    case "2 Plazas" -> Tamano.DOS_PLAZAS;
                    case "King" -> Tamano.KING;
                    default -> Tamano.UNA_PLAZA;
                };
                yield new LavadoVolumen(codigo, fecha, peso, suciedad, cliente, articulo, tamano);
            }
            default -> throw new IllegalStateException("Tipo de lavado no válido.");
        };
    }

    private void avanzarEstadoSeleccionado() {
        OrdenLavado seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla.");
            return;
        }
        try {
            seleccionada.avanzarEstado();
            ordenDAO.actualizarEstado(seleccionada.getCodigo(), seleccionada.getEstado());
            cargarDatosDesdeBD();
        } catch (IllegalStateException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Estado final", ex.getMessage());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error BD", ex.getMessage());
        }
    }

    private void sanitizarOrdenSeleccionada() {
        OrdenLavado seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una orden de la tabla.");
            return;
        }
        if (seleccionada instanceof Sanitizable sanitizable) {
            txtLogSanitizacion.appendText(sanitizable.aplicarDesinfeccionTermica() + "\n");
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "No aplicable", "El Lavado en Seco no admite desinfección térmica.");
        }
    }

    private void cargarDatosDesdeBD() {
        try {
            listaOrdenes.setAll(ordenDAO.listarTodas());
            actualizarCupos();
            txtCodigo.setText(ordenDAO.generarSiguienteCodigo());
        } catch (SQLException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar datos", ex.getMessage());
        }
    }

    private void actualizarCupos() throws SQLException {
        int comun = ordenDAO.contarOrdenesActivasPorTipo("COMUN");
        int seco = ordenDAO.contarOrdenesActivasPorTipo("SECO");
        int volumen = ordenDAO.contarOrdenesActivasPorTipo("VOLUMEN");
        if (lblCupos != null) {
            lblCupos.setText(String.format("Cupos activos -> Común: %d/15 | Seco: %d/8 | Volumen: %d/6", comun, seco, volumen));
        }
    }

    private void aplicarFiltros() {
        if (ordenesFiltradas == null) return;

        String texto = txtBuscarOrden.getText() == null ? "" : txtBuscarOrden.getText().toLowerCase().trim();
        String estadoFiltro = cmbFiltroEstado.getValue() == null ? "Todos" : cmbFiltroEstado.getValue();

        ordenesFiltradas.setPredicate(orden -> {
            if (orden == null) return false;

            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || orden.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || orden.getCliente().getRut().toLowerCase().contains(texto);

            boolean coincideEstado = "Todos".equals(estadoFiltro)
                    || formatearEstado(orden.getEstado()).equals(estadoFiltro);

            return coincideTexto && coincideEstado;
        });
    }

    private String formatearEstado(EstadoOrden estado) {
        return switch (estado) {
            case RECIBIDO -> "Recibido";
            case EN_PROCESO -> "En proceso";
            case LISTO_PARA_RETIRO -> "Listo para retiro";
            case ENTREGADO -> "Entregado";
        };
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
                    OrdenLavado orden = getTableRow().getItem();
                    if (orden == null) return;
                    cargarOrdenEnFormulario(orden);
                });

                btnEliminar.setOnAction(event -> {
                    OrdenLavado orden = getTableRow().getItem();
                    if (orden == null) return;

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Seguro que deseas eliminar la orden " + orden.getCodigo() + "?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText(null);
                    if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                        try {
                            ordenDAO.eliminar(orden.getCodigo());
                            cargarDatosDesdeBD();
                        } catch (SQLException ex) {
                            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", ex.getMessage());
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedor);
            }
        });
    }

    private void cargarOrdenEnFormulario(OrdenLavado orden) {
        this.ordenEnEdicion = orden;

        txtRut.setText(orden.getCliente().getRut());
        txtRut.setEditable(false);
        txtNombre.setText(orden.getCliente().getNombreCompleto());
        txtTelefono.setText(orden.getCliente().getTelefono());
        txtDireccion.setText(orden.getCliente().getDireccion() != null ? orden.getCliente().getDireccion() : "");

        txtCodigo.setText(orden.getCodigo());
        dpFecha.setValue(orden.getFechaIngreso());
        txtPeso.setText(String.valueOf(orden.getPesoKg()));
        cmbSuciedad.setValue(switch (orden.getNivelSuciedad()) {
            case ALTA -> "Alta";
            case EXTREMA -> "Extrema";
            default -> "Normal";
        });

        if (orden instanceof LavadoComun lc) {
            cmbTipoLavado.setValue("Lavado Común");
            cmbTipoSecado.setValue(lc.getTipoSecado() == TipoSecado.SECADORA_A_CALOR ? "Secadora a calor" : "Secado al aire");
            chkDoblado.setSelected(lc.isIncluyeDoblado());
        } else if (orden instanceof LavadoSeco ls) {
            cmbTipoLavado.setValue("Lavado en Seco");
            cmbTipoPrenda.setValue(switch (ls.getTipoPrenda()) {
                case VESTIDO_DE_FIESTA -> "Vestido de fiesta";
                case ABRIGO -> "Abrigo";
                case SEDA_LANA -> "Seda/Lana";
                default -> "Traje";
            });
            spnCantidadPiezas.getValueFactory().setValue(ls.getCantidadPiezas());
        } else if (orden instanceof LavadoVolumen lv) {
            cmbTipoLavado.setValue("Lavado de Volumen");
            cmbTipoArticulo.setValue(switch (lv.getTipoArticulo()) {
                case COBERTOR -> "Cobertor";
                case CORTINAS -> "Cortinas";
                case ALFOMBRA_PEQUENA -> "Alfombra pequeña";
                default -> "Plumón";
            });
            cmbTamano.setValue(switch (lv.getTamano()) {
                case DOS_PLAZAS -> "2 Plazas";
                case KING -> "King";
                default -> "1 Plaza";
            });
        }

        cmbTipoLavado.fireEvent(new javafx.event.ActionEvent()); // Muestra el panel correcto
        recalcularCostoVistaPrevia();

        btnRegistrar.setText("Guardar Cambios (" + orden.getCodigo() + ")");
        btnRegistrar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        btnCancelarEdicion.setVisible(true);
        btnCancelarEdicion.setManaged(true);
    }

    private void configurarBotonCancelar() {
        btnCancelarEdicion = new Button("Cancelar Edición");
        btnCancelarEdicion.setMaxWidth(Double.MAX_VALUE);
        btnCancelarEdicion.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 0;");
        btnCancelarEdicion.setVisible(false);
        btnCancelarEdicion.setManaged(false);
        btnCancelarEdicion.setOnAction(e -> limpiarFormularioOrden());

        if (btnRegistrar.getParent() instanceof VBox contenedorFormulario) {
            int idx = contenedorFormulario.getChildren().indexOf(btnRegistrar);
            contenedorFormulario.getChildren().add(idx + 1, btnCancelarEdicion);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void limpiarFormularioOrden() {

        ordenEnEdicion = null;
        if (btnCancelarEdicion != null) {
            btnCancelarEdicion.setVisible(false);
            btnCancelarEdicion.setManaged(false);
        }

        txtRut.setEditable(true);
        btnRegistrar.setText("Registrar Orden (Estado: Recibido)");
        btnRegistrar.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold;");

        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();

        dpFecha.setValue(LocalDate.now());
        txtPeso.clear();
        cmbSuciedad.getSelectionModel().selectFirst();

        cmbTipoLavado.getSelectionModel().selectFirst();
        cmbTipoLavado.fireEvent(new javafx.event.ActionEvent());
        cmbTipoSecado.getSelectionModel().selectFirst();
        chkDoblado.setSelected(false);

        cmbTipoPrenda.getSelectionModel().selectFirst();
        spnCantidadPiezas.getValueFactory().setValue(1);

        cmbTipoArticulo.getSelectionModel().selectFirst();
        cmbTamano.getSelectionModel().selectFirst();

        lblCostoTotal.setText("$ 0 CLP");

        try {
            txtCodigo.setText(ordenDAO.generarSiguienteCodigo());
        } catch (SQLException ignored) {
        }
    }
}

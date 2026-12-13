package cli;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Objects;

public class EmpresasController {

    // --- Menú lateral ---
    @FXML private Button btnNavInicio;
    @FXML private Button btnNavCandidaturas;
    @FXML private Button btnNavAnadir;
    @FXML private Button btnNavEmpresas;
    @FXML private Button btnNavContactos;
    @FXML private Button btnNavEstadisticas;

    // --- Tabla y búsqueda ---
    @FXML private TextField txtBuscarEmpresa;
    @FXML private TableView<Empresa> tablaEmpresas;
    @FXML private TableColumn<Empresa, Integer> colIdEmpresa;
    @FXML private TableColumn<Empresa, String> colNombreEmpresa;
    @FXML private TableColumn<Empresa, String> colSectorEmpresa;
    @FXML private TableColumn<Empresa, String> colWebEmpresa;
    @FXML private TableColumn<Empresa, LocalDate> colFechaRegistroEmpresa;
    @FXML private TableColumn<Empresa, Void> colAccionesEmpresa;

    // --- Formulario ---
    @FXML private Label lblTituloFormEmpresa;
    @FXML private TextField txtNombreEmpresa;
    @FXML private TextField txtSectorEmpresa;
    @FXML private TextField txtWebEmpresa;
    @FXML private Button btnLimpiarEmpresa;
    @FXML private Button btnGuardarEmpresa;

    // --- Datos y estado de edición ---
    private final ObservableList<Empresa> datosEmpresas = FXCollections.observableArrayList();
    private FilteredList<Empresa> empresasFiltradas;
    private Empresa empresaEnEdicion = null;
    private int siguienteId = 1;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusqueda();
        configurarNavegacion();
        cargarDatosEjemplo();
        limpiarFormulario();
    }

    private void configurarColumnas() {
        colIdEmpresa.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        colNombreEmpresa.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colSectorEmpresa.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getSector()));
        colWebEmpresa.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getWeb()));
        colFechaRegistroEmpresa.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaRegistro()));

        colAccionesEmpresa.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Borrar");
            private final HBox contenedor = new HBox(6, btnEditar, btnEliminar);

            {
                contenedor.setAlignment(Pos.CENTER);
                btnEditar.setStyle("-fx-background-color: #EEF2FF; -fx-text-fill: #4F46E5; -fx-cursor: hand; -fx-font-size: 11px;");
                btnEliminar.setStyle("-fx-background-color: #FEF2F2; -fx-text-fill: #DC2626; -fx-cursor: hand; -fx-font-size: 11px;");

                btnEditar.setOnAction(e -> {
                    Empresa empresa = getTableView().getItems().get(getIndex());
                    cargarEnFormulario(empresa);
                });

                btnEliminar.setOnAction(e -> {
                    Empresa empresa = getTableView().getItems().get(getIndex());
                    eliminarEmpresa(empresa);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedor);
            }
        });
    }

    private void configurarBusqueda() {
        empresasFiltradas = new FilteredList<>(datosEmpresas, e -> true);

        txtBuscarEmpresa.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            empresasFiltradas.setPredicate(empresa -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideNombre = empresa.getNombre() != null && empresa.getNombre().toLowerCase().contains(filtro);
                boolean coincideSector = empresa.getSector() != null && empresa.getSector().toLowerCase().contains(filtro);
                return coincideNombre || coincideSector;
            });
        });

        SortedList<Empresa> empresasOrdenadas = new SortedList<>(empresasFiltradas);
        empresasOrdenadas.comparatorProperty().bind(tablaEmpresas.comparatorProperty());
        tablaEmpresas.setItems(empresasOrdenadas);
    }

    private void configurarNavegacion() {
        btnNavInicio.setOnAction(e -> navegarA("/fxml/inicio.fxml"));
        btnNavCandidaturas.setOnAction(e -> navegarA("/fxml/listado.fxml"));
        btnNavAnadir.setOnAction(e -> navegarA("/fxml/anadir_candidatura.fxml"));
        btnNavEmpresas.setOnAction(e -> txtBuscarEmpresa.requestFocus());
        btnNavContactos.setOnAction(e -> navegarA("/fxml/contactos.fxml"));
        btnNavEstadisticas.setOnAction(e -> navegarA("/fxml/estadisticas.fxml"));
    }

    @FXML
    private void guardarEmpresa() {
        String nombre = txtNombreEmpresa.getText() == null ? "" : txtNombreEmpresa.getText().trim();
        String sector = txtSectorEmpresa.getText() == null ? "" : txtSectorEmpresa.getText().trim();
        String web = txtWebEmpresa.getText() == null ? "" : txtWebEmpresa.getText().trim();

        if (nombre.isEmpty() || sector.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios", "Debes completar al menos el Nombre y el Sector de la empresa.");
            return;
        }

        if (!web.isEmpty() && !web.startsWith("http://") && !web.startsWith("https://")) {
            web = "https://" + web;
        }

        if (empresaEnEdicion == null) {
            Empresa nueva = new Empresa(siguienteId++, nombre, sector, web, LocalDate.now());
            datosEmpresas.add(nueva);
        } else {
            empresaEnEdicion.setNombre(nombre);
            empresaEnEdicion.setSector(sector);
            empresaEnEdicion.setWeb(web);
            tablaEmpresas.refresh();
        }

        limpiarFormulario();
    }

    @FXML
    private void limpiarFormulario() {
        empresaEnEdicion = null;
        lblTituloFormEmpresa.setText("Nueva Empresa");
        txtNombreEmpresa.clear();
        txtSectorEmpresa.clear();
        txtWebEmpresa.clear();
        tablaEmpresas.getSelectionModel().clearSelection();
    }

    private void cargarEnFormulario(Empresa empresa) {
        empresaEnEdicion = empresa;
        lblTituloFormEmpresa.setText("Editar Empresa #" + empresa.getId());
        txtNombreEmpresa.setText(empresa.getNombre());
        txtSectorEmpresa.setText(empresa.getSector());
        txtWebEmpresa.setText(empresa.getWeb());
        txtNombreEmpresa.requestFocus();
    }

    private void eliminarEmpresa(Empresa empresa) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar empresa");
        confirmacion.setHeaderText("¿Eliminar \"" + empresa.getNombre() + "\"?");
        confirmacion.setContentText("Esta acción quitará la empresa del listado actual.");

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                if (Objects.equals(empresaEnEdicion, empresa)) {
                    limpiarFormulario();
                }
                datosEmpresas.remove(empresa);
            }
        });
    }

    private void navegarA(String rutaFxml) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(rutaFxml)));
            Stage stage = (Stage) tablaEmpresas.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException | NullPointerException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Navegación", "No se pudo abrir la vista: " + rutaFxml);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void cargarDatosEjemplo() {
        Empresa e1 = new Empresa(siguienteId++, "Indra Sistemas", "Consultoría IT", "https://www.indracompany.com", LocalDate.now().minusDays(12));
        Empresa e2 = new Empresa(siguienteId++, "Accenture", "Servicios Tecnológicos", "https://www.accenture.com", LocalDate.now().minusDays(7));
        Empresa e3 = new Empresa(siguienteId++, "BBVA", "Banca", "https://www.bbva.com", LocalDate.now().minusDays(2));
        datosEmpresas.setAll(e1, e2, e3);
    }

    // Modelo interno de ejemplo; cámbialo por tu clase de modelo si ya existe
    public static class Empresa {
        private final int id;
        private String nombre;
        private String sector;
        private String web;
        private final LocalDate fechaRegistro;

        public Empresa(int id, String nombre, String sector, String web, LocalDate fechaRegistro) {
            this.id = id;
            this.nombre = nombre;
            this.sector = sector;
            this.web = web;
            this.fechaRegistro = fechaRegistro;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getSector() { return sector; }
        public void setSector(String sector) { this.sector = sector; }
        public String getWeb() { return web; }
        public void setWeb(String web) { this.web = web; }
        public LocalDate getFechaRegistro() { return fechaRegistro; }
    }
}
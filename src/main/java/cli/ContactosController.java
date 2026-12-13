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

public class ContactosController {

    // --- Menú lateral ---
    @FXML private Button btnNavInicio;
    @FXML private Button btnNavCandidaturas;
    @FXML private Button btnNavAnadir;
    @FXML private Button btnNavEmpresas;
    @FXML private Button btnNavContactos;
    @FXML private Button btnNavEstadisticas;

    // --- Tabla y búsqueda ---
    @FXML private TextField txtBuscarContacto;
    @FXML private TableView<Contacto> tablaContactos;
    @FXML private TableColumn<Contacto, String> colNombreContacto;
    @FXML private TableColumn<Contacto, String> colEmpresaContacto;
    @FXML private TableColumn<Contacto, String> colPuestoContacto;
    @FXML private TableColumn<Contacto, String> colEmailContacto;
    @FXML private TableColumn<Contacto, String> colTelefonoContacto;
    @FXML private TableColumn<Contacto, LocalDate> colFechaContacto;
    @FXML private TableColumn<Contacto, Void> colAccionesContacto;

    // --- Formulario ---
    @FXML private Label lblTituloFormContacto;
    @FXML private TextField txtNombreContacto;
    @FXML private TextField txtEmailContacto;
    @FXML private TextField txtTelefonoContacto;
    @FXML private ComboBox<String> cmbEmpresaContacto;
    @FXML private TextField txtPuestoContacto;
    @FXML private DatePicker dpFechaContacto;
    @FXML private TextArea txtNotasContacto;
    @FXML private Button btnLimpiarContacto;
    @FXML private Button btnGuardarContacto;

    // --- Datos y estado ---
    private final ObservableList<Contacto> datosContactos = FXCollections.observableArrayList();
    private FilteredList<Contacto> contactosFiltrados;
    private Contacto contactoEnEdicion = null;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarComboEmpresas();
        configurarBusqueda();
        configurarNavegacion();
        cargarDatosEjemplo();
        limpiarFormulario();
    }

    private void configurarColumnas() {
        colNombreContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colEmpresaContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmpresa()));
        colPuestoContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPuesto()));
        colEmailContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colTelefonoContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));

        if (colFechaContacto != null) {
            colFechaContacto.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaUltimoContacto()));
        }

        colAccionesContacto.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Borrar");
            private final HBox contenedor = new HBox(6, btnEditar, btnEliminar);

            {
                contenedor.setAlignment(Pos.CENTER);
                btnEditar.setStyle("-fx-background-color: #EEF2FF; -fx-text-fill: #4F46E5; -fx-cursor: hand; -fx-font-size: 11px;");
                btnEliminar.setStyle("-fx-background-color: #FEF2F2; -fx-text-fill: #DC2626; -fx-cursor: hand; -fx-font-size: 11px;");

                btnEditar.setOnAction(e -> {
                    Contacto contacto = getTableView().getItems().get(getIndex());
                    cargarEnFormulario(contacto);
                });

                btnEliminar.setOnAction(e -> {
                    Contacto contacto = getTableView().getItems().get(getIndex());
                    eliminarContacto(contacto);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : contenedor);
            }
        });
    }

    private void configurarComboEmpresas() {
        // Sustituye esta lista por tu servicio/repositorio de empresas del proyecto
        cmbEmpresaContacto.setItems(FXCollections.observableArrayList(
                "Indra Sistemas",
                "Accenture",
                "NTT Data",
                "BBVA"
        ));
    }

    private void configurarBusqueda() {
        contactosFiltrados = new FilteredList<>(datosContactos, c -> true);

        txtBuscarContacto.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            contactosFiltrados.setPredicate(contacto -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideNombre = contacto.getNombre() != null && contacto.getNombre().toLowerCase().contains(filtro);
                boolean coincideEmpresa = contacto.getEmpresa() != null && contacto.getEmpresa().toLowerCase().contains(filtro);
                boolean coincidePuesto = contacto.getPuesto() != null && contacto.getPuesto().toLowerCase().contains(filtro);
                boolean coincideEmail = contacto.getEmail() != null && contacto.getEmail().toLowerCase().contains(filtro);
                return coincideNombre || coincideEmpresa || coincidePuesto || coincideEmail;
            });
        });

        SortedList<Contacto> contactosOrdenados = new SortedList<>(contactosFiltrados);
        contactosOrdenados.comparatorProperty().bind(tablaContactos.comparatorProperty());
        tablaContactos.setItems(contactosOrdenados);
    }

    private void configurarNavegacion() {
        btnNavInicio.setOnAction(e -> navegarA("/fxml/inicio.fxml"));
        btnNavCandidaturas.setOnAction(e -> navegarA("/fxml/listado.fxml"));
        btnNavAnadir.setOnAction(e -> navegarA("/fxml/anadir_candidatura.fxml"));
        btnNavEmpresas.setOnAction(e -> navegarA("/fxml/empresas.fxml"));
        btnNavContactos.setOnAction(e -> txtBuscarContacto.requestFocus());
        btnNavEstadisticas.setOnAction(e -> navegarA("/fxml/estadisticas.fxml"));
    }

    @FXML
    private void guardarContacto() {
        String nombre = textoLimpio(txtNombreContacto.getText());
        String email = textoLimpio(txtEmailContacto.getText());
        String telefono = textoLimpio(txtTelefonoContacto.getText());
        String empresa = cmbEmpresaContacto.getValue();
        String puesto = textoLimpio(txtPuestoContacto.getText());
        LocalDate fecha = dpFechaContacto.getValue();
        String notas = textoLimpio(txtNotasContacto.getText());

        if (nombre.isEmpty() || email.isEmpty() || empresa == null || empresa.isBlank()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                    "Completa al menos el Nombre, el Email y la Empresa del contacto.");
            return;
        }

        if (contactoEnEdicion == null) {
            Contacto nuevo = new Contacto(nombre, empresa, puesto, email, telefono, fecha, notas);
            datosContactos.add(nuevo);
        } else {
            contactoEnEdicion.setNombre(nombre);
            contactoEnEdicion.setEmpresa(empresa);
            contactoEnEdicion.setPuesto(puesto);
            contactoEnEdicion.setEmail(email);
            contactoEnEdicion.setTelefono(telefono);
            contactoEnEdicion.setFechaUltimoContacto(fecha);
            contactoEnEdicion.setNotas(notas);
            tablaContactos.refresh();
        }

        limpiarFormulario();
    }

    @FXML
    private void limpiarFormulario() {
        contactoEnEdicion = null;
        lblTituloFormContacto.setText("Nuevo Contacto");
        txtNombreContacto.clear();
        txtEmailContacto.clear();
        txtTelefonoContacto.clear();
        cmbEmpresaContacto.setValue(null);
        txtPuestoContacto.clear();
        dpFechaContacto.setValue(null);
        txtNotasContacto.clear();
        tablaContactos.getSelectionModel().clearSelection();
    }

    private void cargarEnFormulario(Contacto contacto) {
        contactoEnEdicion = contacto;
        lblTituloFormContacto.setText("Editar Contacto");
        txtNombreContacto.setText(contacto.getNombre());
        txtEmailContacto.setText(contacto.getEmail());
        txtTelefonoContacto.setText(contacto.getTelefono());
        cmbEmpresaContacto.setValue(contacto.getEmpresa());
        txtPuestoContacto.setText(contacto.getPuesto());
        dpFechaContacto.setValue(contacto.getFechaUltimoContacto());
        txtNotasContacto.setText(contacto.getNotas());
        txtNombreContacto.requestFocus();
    }

    private void eliminarContacto(Contacto contacto) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar contacto");
        confirmacion.setHeaderText("¿Eliminar a " + contacto.getNombre() + "?");
        confirmacion.setContentText("Se quitará de la lista de contactos.");

        confirmacion.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK) {
                if (Objects.equals(contactoEnEdicion, contacto)) {
                    limpiarFormulario();
                }
                datosContactos.remove(contacto);
            }
        });
    }

    private void navegarA(String rutaFxml) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(rutaFxml)));
            Stage stage = (Stage) tablaContactos.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException | NullPointerException ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Navegación", "No se pudo cargar la vista: " + rutaFxml);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private String textoLimpio(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void cargarDatosEjemplo() {
        datosContactos.setAll(
                new Contacto("Lucía Martín", "Indra Sistemas", "HR Recruiter", "lucia.martin@indra.es", "+34 600 111 222", LocalDate.now().minusDays(3), "Contacto por LinkedIn"),
                new Contacto("Carlos Ruiz", "Accenture", "Engineering Manager", "carlos.ruiz@accenture.com", "+34 600 333 444", LocalDate.now().minusDays(9), "Entrevista técnica")
        );
    }

    public static class Contacto {
        private String nombre;
        private String empresa;
        private String puesto;
        private String email;
        private String telefono;
        private LocalDate fechaUltimoContacto;
        private String notas;

        public Contacto(String nombre, String empresa, String puesto, String email, String telefono, LocalDate fechaUltimoContacto, String notas) {
            this.nombre = nombre;
            this.empresa = empresa;
            this.puesto = puesto;
            this.email = email;
            this.telefono = telefono;
            this.fechaUltimoContacto = fechaUltimoContacto;
            this.notas = notas;
        }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getEmpresa() { return empresa; }
        public void setEmpresa(String empresa) { this.empresa = empresa; }
        public String getPuesto() { return puesto; }
        public void setPuesto(String puesto) { this.puesto = puesto; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public LocalDate getFechaUltimoContacto() { return fechaUltimoContacto; }
        public void setFechaUltimoContacto(LocalDate fechaUltimoContacto) { this.fechaUltimoContacto = fechaUltimoContacto; }
        public String getNotas() { return notas; }
        public void setNotas(String notas) { this.notas = notas; }
    }
}
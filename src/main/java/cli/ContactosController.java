package cli;

import Repository.EmpresaRepository;
import Repository.EmpresaRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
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
import javafx.util.StringConverter;
import model.Contacto;
import model.Empresa;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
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
    @FXML private ComboBox<Empresa> cmbEmpresaContacto;
    @FXML private TextField txtPuestoContacto;
    @FXML private DatePicker dpFechaContacto;
    @FXML private TextArea txtNotasContacto;
    @FXML private Button btnLimpiarContacto;
    @FXML private Button btnGuardarContacto;

    // --- Persistencia y datos ---
    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("candidaturasPU");
    private final EmpresaRepository empresaRepository = new EmpresaRepositoryImpl(emf);

    private final ObservableList<Contacto> datosContactos = FXCollections.observableArrayList();
    private FilteredList<Contacto> contactosFiltrados;
    private Contacto contactoEnEdicion = null;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarComboEmpresas();
        configurarBusqueda();
        configurarNavegacion();
        cargarContactosDesdeBd();
        limpiarFormulario();
    }

    private void configurarColumnas() {
        colNombreContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colEmpresaContacto.setCellValueFactory(cell -> {
            Empresa emp = cell.getValue().getEmpresaActual();
            return new SimpleStringProperty(emp != null ? emp.getNombre() : "");
        });
        colPuestoContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPuesto()));
        colEmailContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colTelefonoContacto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));

        if (colFechaContacto != null) {
            colFechaContacto.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaContacto()));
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
        cmbEmpresaContacto.setConverter(new StringConverter<>() {
            @Override
            public String toString(Empresa empresa) {
                return empresa == null ? "" : empresa.getNombre();
            }

            @Override
            public Empresa fromString(String string) {
                if (string == null || string.isBlank()) return null;
                return cmbEmpresaContacto.getItems().stream()
                        .filter(e -> string.equalsIgnoreCase(e.getNombre()))
                        .findFirst()
                        .orElse(null);
            }
        });
        cmbEmpresaContacto.setItems(FXCollections.observableArrayList(empresaRepository.findAll()));
    }

    private void configurarBusqueda() {
        contactosFiltrados = new FilteredList<>(datosContactos, c -> true);

        txtBuscarContacto.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            contactosFiltrados.setPredicate(contacto -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                String nombreEmp = contacto.getEmpresaActual() != null ? contacto.getEmpresaActual().getNombre() : "";
                boolean coincideNombre = contacto.getNombre() != null && contacto.getNombre().toLowerCase().contains(filtro);
                boolean coincideEmpresa = nombreEmp.toLowerCase().contains(filtro);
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
        btnNavInicio.setOnAction(e -> navegarA("/inicio.fxml"));
        btnNavCandidaturas.setOnAction(e -> navegarA("/listado.fxml"));
        btnNavAnadir.setOnAction(e -> navegarA("/formulario.fxml"));
        btnNavEmpresas.setOnAction(e -> navegarA("/empresas.fxml"));
        btnNavContactos.setOnAction(e -> txtBuscarContacto.requestFocus());
        btnNavEstadisticas.setOnAction(e -> navegarA("/estadisticas.fxml"));
    }

    private void cargarContactosDesdeBd() {
        EntityManager em = emf.createEntityManager();
        try {
            List<Contacto> lista = em.createQuery(
                    "SELECT c FROM Contacto c LEFT JOIN FETCH c.empresaActual", Contacto.class
            ).getResultList();
            datosContactos.setAll(lista);
        } finally {
            em.close();
        }
    }

    @FXML
    private void guardarContacto() {
        String nombre = textoLimpio(txtNombreContacto.getText());
        String email = textoLimpio(txtEmailContacto.getText());
        String telefono = textoLimpio(txtTelefonoContacto.getText());
        Empresa empresa = cmbEmpresaContacto.getValue();
        String puesto = textoLimpio(txtPuestoContacto.getText());
        LocalDate fecha = dpFechaContacto.getValue();
        String notas = textoLimpio(txtNotasContacto.getText());

        if (nombre.isEmpty() || email.isEmpty() || empresa == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                    "Completa al menos el Nombre, el Email y selecciona una Empresa.");
            return;
        }

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Empresa empresaGestionada = empresa.getId() != null ? em.find(Empresa.class, empresa.getId()) : em.merge(empresa);

            if (contactoEnEdicion == null) {
                Contacto nuevo = new Contacto();
                nuevo.setNombre(nombre);
                nuevo.setEmpresaActual(empresaGestionada);
                nuevo.setPuesto(puesto);
                nuevo.setEmail(email);
                nuevo.setTelefono(telefono);
                nuevo.setFechaContacto(fecha);
                nuevo.setNotas(notas);
                em.persist(nuevo);
                em.getTransaction().commit();
                datosContactos.add(nuevo);
            } else {
                contactoEnEdicion.setNombre(nombre);
                contactoEnEdicion.setEmpresaActual(empresaGestionada);
                contactoEnEdicion.setPuesto(puesto);
                contactoEnEdicion.setEmail(email);
                contactoEnEdicion.setTelefono(telefono);
                contactoEnEdicion.setFechaContacto(fecha);
                contactoEnEdicion.setNotas(notas);
                Contacto actualizado = em.merge(contactoEnEdicion);
                em.getTransaction().commit();

                int indice = datosContactos.indexOf(contactoEnEdicion);
                if (indice >= 0) {
                    datosContactos.set(indice, actualizado);
                }
                tablaContactos.refresh();
            }

            limpiarFormulario();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo guardar el contacto en la base de datos: " + ex.getMessage());
        } finally {
            em.close();
        }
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

        Empresa empActual = contacto.getEmpresaActual();
        if (empActual != null && empActual.getId() != null) {
            Empresa match = cmbEmpresaContacto.getItems().stream()
                    .filter(e -> Objects.equals(e.getId(), empActual.getId()))
                    .findFirst()
                    .orElse(empActual);
            cmbEmpresaContacto.setValue(match);
        } else {
            cmbEmpresaContacto.setValue(null);
        }

        txtPuestoContacto.setText(contacto.getPuesto());
        dpFechaContacto.setValue(contacto.getFechaContacto());
        txtNotasContacto.setText(contacto.getNotas());
        txtNombreContacto.requestFocus();
    }

    private void eliminarContacto(Contacto contacto) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar contacto");
        confirmacion.setHeaderText("¿Eliminar a " + contacto.getNombre() + "?");
        confirmacion.setContentText("Se eliminará de la base de datos.");

        confirmacion.showAndWait().ifPresent(resp -> {
            if (resp == ButtonType.OK) {
                EntityManager em = emf.createEntityManager();
                try {
                    em.getTransaction().begin();
                    Contacto gestionado = em.contains(contacto) ? contacto : em.merge(contacto);
                    em.remove(gestionado);
                    em.getTransaction().commit();

                    if (Objects.equals(contactoEnEdicion, contacto)) {
                        limpiarFormulario();
                    }
                    datosContactos.remove(contacto);
                } catch (Exception ex) {
                    if (em.getTransaction().isActive()) em.getTransaction().rollback();
                    mostrarAlerta(Alert.AlertType.ERROR, "Error al borrar",
                            "No se pudo eliminar el contacto: " + ex.getMessage());
                } finally {
                    em.close();
                }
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
}
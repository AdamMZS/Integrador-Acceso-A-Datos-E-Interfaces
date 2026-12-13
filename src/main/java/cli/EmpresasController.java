package cli;

import Repository.EmpresaRepository;
import Repository.EmpresaRepositoryImpl;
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
import model.Empresa;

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
    @FXML private TableColumn<Empresa, Long> colIdEmpresa;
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

    // --- Persistencia y datos ---
    private final EntityManagerFactory emf = Persistence.createEntityManagerFactory("candidaturasPU");
    private final EmpresaRepository empresaRepository = new EmpresaRepositoryImpl(emf);

    private final ObservableList<Empresa> datosEmpresas = FXCollections.observableArrayList();
    private FilteredList<Empresa> empresasFiltradas;
    private Empresa empresaEnEdicion = null;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusqueda();
        configurarNavegacion();
        cargarEmpresasDesdeBd();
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
        btnNavInicio.setOnAction(e -> navegarA("/inicio.fxml"));
        btnNavCandidaturas.setOnAction(e -> navegarA("/listado.fxml"));
        btnNavAnadir.setOnAction(e -> navegarA("/formulario.fxml"));
        btnNavEmpresas.setOnAction(e -> txtBuscarEmpresa.requestFocus());
        btnNavContactos.setOnAction(e -> navegarA("/contactos.fxml"));
        btnNavEstadisticas.setOnAction(e -> navegarA("/estadisticas.fxml"));
    }

    private void cargarEmpresasDesdeBd() {
        datosEmpresas.setAll(empresaRepository.findAll());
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

        try {
            if (empresaEnEdicion == null) {
                Empresa nueva = new Empresa();
                nueva.setNombre(nombre);
                nueva.setSector(sector);
                nueva.setWeb(web);
                nueva.setFechaRegistro(LocalDate.now());

                Empresa guardada = empresaRepository.save(nueva);
                datosEmpresas.add(guardada);
            } else {
                empresaEnEdicion.setNombre(nombre);
                empresaEnEdicion.setSector(sector);
                empresaEnEdicion.setWeb(web);

                Empresa actualizada = empresaRepository.save(empresaEnEdicion);
                int indice = datosEmpresas.indexOf(empresaEnEdicion);
                if (indice >= 0) {
                    datosEmpresas.set(indice, actualizada);
                }
                tablaEmpresas.refresh();
            }

            limpiarFormulario();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", "No se pudo guardar la empresa en la base de datos: " + ex.getMessage());
        }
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
        confirmacion.setContentText("Esta acción eliminará la empresa de la base de datos.");

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    empresaRepository.delete(empresa);
                    if (Objects.equals(empresaEnEdicion, empresa)) {
                        limpiarFormulario();
                    }
                    datosEmpresas.remove(empresa);
                } catch (Exception ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error al borrar", "No se pudo eliminar la empresa: " + ex.getMessage());
                }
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
}
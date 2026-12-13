package cli;

import dao.CandidaturaDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Candidatura;
import model.Oferta;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DetalleController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // --- Menú lateral ---
    @FXML private Button btnNavInicio;
    @FXML private Button btnNavCandidaturas;
    @FXML private Button btnNavAnadir;
    @FXML private Button btnNavEmpresas;
    @FXML private Button btnNavContactos;
    @FXML private Button btnNavEstadisticas;

    // --- Acciones principales ---
    @FXML private Button btnVolver;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnAsistenteIA;

    // --- Cabecera y datos de la candidatura ---
    @FXML private Label lblTituloPrincipal;
    @FXML private Label lblSubtituloEmpresa;
    @FXML private Label lblBadgeEstadoTop;
    @FXML private Label lblId;
    @FXML private Label lblTitulo;
    @FXML private Label lblEmpresa;
    @FXML private Label lblEstado;
    @FXML private Label lblFecha;
    @FXML private Label lblSalario;
    @FXML private Label lblDescripcion;
    @FXML private Hyperlink linkOferta;

    // --- Entrevistas ---
    @FXML private TableView<Object> tablaEntrevistas; // TODO: Cambia Object por tu clase/record Entrevista
    @FXML private TableColumn<Object, String> colFechaEntrevista;
    @FXML private TableColumn<Object, String> colTipoEntrevista;
    @FXML private TableColumn<Object, String> colResultadoEntrevista;
    @FXML private TableColumn<Object, String> colNotasEntrevista;
    @FXML private DatePicker dpFechaEntrevista;
    @FXML private ComboBox<String> cmbTipoEntrevista; // TODO: O tu enum TipoEntrevista
    @FXML private ComboBox<String> cmbResultadoEntrevista; // TODO: O tu enum ResultadoEntrevista
    @FXML private TextField txtNotasEntrevista;
    @FXML private Button btnAnadirEntrevista;

    // --- Notas con fecha ---
    @FXML private TableView<NotaSeguimiento> tablaNotas; // TODO: Sustituye por tu clase/record de nota si ya existe
    @FXML private TableColumn<NotaSeguimiento, String> colFechaNota;
    @FXML private TableColumn<NotaSeguimiento, String> colContenidoNota;
    @FXML private TextField txtNuevaNota;
    @FXML private Button btnAnadirNota;

    private final CandidaturaDAO candidaturaDAO = new CandidaturaDAO();
    private final ObservableList<Object> entrevistasData = FXCollections.observableArrayList();
    private final ObservableList<NotaSeguimiento> notasData = FXCollections.observableArrayList();
    private Candidatura candidatura;

    public record NotaSeguimiento(LocalDate fecha, String contenido) {}

    @FXML
    public void initialize() {
        configurarNavegacion();
        configurarTablasYControles();

        btnVolver.setOnAction(event -> cambiarVista("/listado.fxml", event));
        btnEliminar.setOnAction(this::eliminar);
        btnEditar.setOnAction(this::editar);
    }

    private void configurarNavegacion() {
        btnNavInicio.setOnAction(e -> cambiarVista("/inicio.fxml", e));
        btnNavCandidaturas.setOnAction(e -> cambiarVista("/listado.fxml", e));
        btnNavAnadir.setOnAction(e -> cambiarVista("/formulario.fxml", e));
        btnNavEmpresas.setOnAction(e -> cambiarVista("/empresas.fxml", e));         // TODO: Verifica ruta FXML
        btnNavContactos.setOnAction(e -> cambiarVista("/contactos.fxml", e));       // TODO: Verifica ruta FXML
        btnNavEstadisticas.setOnAction(e -> cambiarVista("/estadisticas.fxml", e)); // TODO: Verifica ruta FXML
    }

    private void configurarTablasYControles() {
        // Valores por defecto en combos de entrevista
        cmbTipoEntrevista.getItems().setAll("Técnica", "RR. HH.", "Cultural", "Manager");
        cmbResultadoEntrevista.getItems().setAll("Pendiente", "Aprobada", "Rechazada");
        dpFechaEntrevista.setValue(LocalDate.now());

        // Columnas de entrevistas (TODO: Adapta getters/métodos a tu modelo Entrevista)
        colFechaEntrevista.setCellValueFactory(cell -> new SimpleStringProperty(""));
        colTipoEntrevista.setCellValueFactory(cell -> new SimpleStringProperty(""));
        colResultadoEntrevista.setCellValueFactory(cell -> new SimpleStringProperty(""));
        colNotasEntrevista.setCellValueFactory(cell -> new SimpleStringProperty(""));
        tablaEntrevistas.setItems(entrevistasData);

        // Columnas de notas con fecha
        colFechaNota.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().fecha() != null ? cell.getValue().fecha().format(FORMATO_FECHA) : "-")
        );
        colContenidoNota.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().contenido() != null ? cell.getValue().contenido() : "")
        );
        tablaNotas.setItems(notasData);
    }

    private void cambiarVista(String rutaFxml, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException ex) {
            throw new RuntimeException("No se pudo cargar la vista: " + rutaFxml, ex);
        }
    }

    public void setCandidatura(Candidatura c) {
        this.candidatura = c;
        if (c == null) return;

        String estadoTexto = c.estadoCandidatura() != null ? c.estadoCandidatura().name() : "-";

        lblTituloPrincipal.setText(c.titulo());
        lblSubtituloEmpresa.setText(c.empresa() + " - Candidatura #" + c.id());
        lblBadgeEstadoTop.setText(estadoTexto);

        lblId.setText("#" + c.id());
        lblTitulo.setText(c.titulo());
        lblEmpresa.setText(c.empresa());
        lblEstado.setText(estadoTexto);
        lblFecha.setText(c.fechaPostulacion() != null ? c.fechaPostulacion().format(FORMATO_FECHA) : "-");

        // TODO: Si añades salario o descripción separada al record Candidatura, cámbialo aquí
        lblSalario.setText("No especificado");
        lblDescripcion.setText(c.notas() != null && !c.notas().isBlank() ? c.notas() : "Sin descripción disponible.");

        if (c.enlace() != null && !c.enlace().isBlank()) {
            linkOferta.setText(c.enlace());
            linkOferta.setDisable(false);
        } else {
            linkOferta.setText("Sin enlace disponible");
            linkOferta.setDisable(true);
        }

        cargarEntrevistasYNotas(c);
    }

    private void cargarEntrevistasYNotas(Candidatura c) {
        entrevistasData.clear();
        notasData.clear();

        // TODO: Carga entrevistas y notas desde tu DAO/BD para c.id()
        List<Object> entrevistasGuardadas = List.of();
        entrevistasData.addAll(entrevistasGuardadas);
    }

    @FXML
    private void anadirEntrevista(ActionEvent event) {
        if (candidatura == null) return;

        LocalDate fecha = dpFechaEntrevista.getValue();
        String tipo = cmbTipoEntrevista.getValue();
        String resultado = cmbResultadoEntrevista.getValue();
        String notas = txtNotasEntrevista.getText() != null ? txtNotasEntrevista.getText().trim() : "";

        if (fecha == null || tipo == null || tipo.isBlank()) {
            return;
        }

        // TODO: Crea tu objeto Entrevista, guárdalo en BD/DAO y añádelo a entrevistasData
        txtNotasEntrevista.clear();
        cmbResultadoEntrevista.setValue(null);
    }

    @FXML
    private void anadirNota(ActionEvent event) {
        if (candidatura == null) return;

        String contenido = txtNuevaNota.getText() != null ? txtNuevaNota.getText().trim() : "";
        if (contenido.isEmpty()) return;

        NotaSeguimiento nuevaNota = new NotaSeguimiento(LocalDate.now(), contenido);
        notasData.add(nuevaNota);

        // TODO: Persiste la nota en tu DAO/BD asociada a candidatura.id()
        txtNuevaNota.clear();
    }

    @FXML
    private void abrirAsistenteIA(ActionEvent event) {
        if (candidatura == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/asistente_ia.fxml"));
            Parent root = loader.load();

            AsistenteIAController iaController = loader.getController();

            // TODO: Ajusta el constructor o setters de model.Oferta según tu clase real
            Oferta oferta = new Oferta();
            oferta.setTitulo(candidatura.titulo());
            // Si oferta.setEmpresa(...) espera un objeto Empresa:
            // Empresa emp = new Empresa();
            // emp.setNombre(candidatura.empresa());
            // oferta.setEmpresa(emp);

            iaController.setOferta(oferta);

            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Stage modal = new Stage();
            modal.setTitle("Asistente IA - " + candidatura.titulo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(owner);
            modal.setScene(new Scene(root));
            modal.showAndWait();
        } catch (IOException ex) {
            throw new RuntimeException("No se pudo abrir el modal /asistente_ia.fxml", ex);
        }
    }

    private void eliminar(ActionEvent event) {
        if (candidatura != null) {
            candidaturaDAO.eliminar(candidatura.id());
            cambiarVista("/listado.fxml", event);
        }
    }

    private void editar(ActionEvent event) {
        if (candidatura == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/formulario.fxml"));
            Parent root = loader.load();

            FormularioController fc = loader.getController();
            fc.setCandidatura(candidatura);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
}
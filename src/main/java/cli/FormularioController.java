package cli;

import dao.CandidaturaDAO;
import dao.EmpresaDAO; // TODO: Ajusta el paquete/nombre si tu DAO se llama distinto
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.Candidatura;
import model.Empresa;
import model.EstadoCandidatura;

import java.io.IOException;
import java.time.LocalDate;

public class FormularioController {

    private final CandidaturaDAO candidaturaDAO = new CandidaturaDAO();
    private final EmpresaDAO empresaDAO = new EmpresaDAO(); // TODO: Ajusta si no usas EmpresaDAO
    private Candidatura candidaturaEditar;

    @FXML private HBox bannerErrorGeneral;
    @FXML private Button btnCancelar;
    @FXML private ToggleButton btnEstadoAceptado;
    @FXML private ToggleButton btnEstadoEntrevista;
    @FXML private ToggleButton btnEstadoPendiente;
    @FXML private ToggleButton btnEstadoRechazado;
    @FXML private Button btnGuardar;

    @FXML private Button btnNavAnadir;
    @FXML private Button btnNavEmpresas;
    @FXML private Button btnNavContactos;
    @FXML private Button btnNavEstadisticas;
    @FXML private Button btnNavCandidaturas;
    @FXML private Button btnNavInicio;

    @FXML private DatePicker dpFecha;
    @FXML private ToggleGroup grupoEstado;
    @FXML private Label lblBreadcrumbActual;
    @FXML private Label lblErrorEmpresa;
    @FXML private Label lblErrorFecha;
    @FXML private Label lblErrorTitulo;
    @FXML private Label lblNotaInferior;
    @FXML private Label lblSubtituloPagina;
    @FXML private Label lblTituloPagina;
    @FXML private Label lblTituloTarjeta;

    @FXML private ComboBox<Empresa> cmbEmpresa;
    @FXML private TextField txtEnlace;
    @FXML private TextField txtSalario;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtTitulo;

    @FXML
    public void initialize() {
        configurarNavegacion();
        cargarEmpresas();
        btnCancelar.setOnAction(e -> cambiarVista("/listado.fxml", e));
        btnGuardar.setOnAction(this::guardar);
    }

    private void configurarNavegacion() {
        btnNavInicio.setOnAction(e -> cambiarVista("/inicio.fxml", e));
        btnNavCandidaturas.setOnAction(e -> cambiarVista("/listado.fxml", e));
        btnNavAnadir.setOnAction(e -> cambiarVista("/formulario.fxml", e));
        btnNavEmpresas.setOnAction(e -> cambiarVista("/empresas.fxml", e));       // TODO: Verifica ruta FXML
        btnNavContactos.setOnAction(e -> cambiarVista("/contactos.fxml", e));     // TODO: Verifica ruta FXML
        btnNavEstadisticas.setOnAction(e -> cambiarVista("/estadisticas.fxml", e)); // TODO: Verifica ruta FXML
    }

    private void cargarEmpresas() {
        try {
            // TODO: Sustituye listarTodas() por el método real de tu EmpresaDAO (ej. obtenerTodos(), findAll(), etc.)
            cmbEmpresa.getItems().setAll(empresaDAO.listarTodas());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String obtenerNombreEmpresa(Empresa empresa) {
        if (empresa == null) return "";
        // TODO: Si Empresa es un record usa empresa.nombre(); si es clase con getter usa empresa.getNombre()
        return empresa.toString();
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
        this.candidaturaEditar = c;
        if (c != null) {
            lblBreadcrumbActual.setText("Editar Candidatura");
            lblTituloPagina.setText("Editar Candidatura");
            lblSubtituloPagina.setText("Modifica los datos");
            txtTitulo.setText(c.titulo());

            if (c.empresa() != null && !c.empresa().isBlank()) {
                cmbEmpresa.getItems().stream()
                        .filter(emp -> obtenerNombreEmpresa(emp).equalsIgnoreCase(c.empresa().trim()))
                        .findFirst()
                        .ifPresent(cmbEmpresa::setValue);
            }

            dpFecha.setValue(c.fechaPostulacion());
            txtEnlace.setText(c.enlace() != null ? c.enlace() : "");
            txtDescripcion.setText(c.notas() != null ? c.notas() : "");

            if (c.estadoCandidatura() != null) {
                switch (c.estadoCandidatura()) {
                    case PENDIENTE -> btnEstadoPendiente.setSelected(true);
                    case ENTREVISTA -> btnEstadoEntrevista.setSelected(true);
                    case RECHAZADO -> btnEstadoRechazado.setSelected(true);
                    case ACEPTADO -> btnEstadoAceptado.setSelected(true);
                }
            }
        }
    }

    private void guardar(ActionEvent event) {
        ocultarErrores();

        String titulo = txtTitulo.getText() != null ? txtTitulo.getText().trim() : "";
        Empresa empresaSeleccionada = cmbEmpresa.getValue();
        String empresa = obtenerNombreEmpresa(empresaSeleccionada).trim();
        LocalDate fecha = dpFecha.getValue();

        boolean valido = true;

        if (titulo.isEmpty()) {
            mostrarErrorCampo(lblErrorTitulo, "El título es obligatorio.");
            valido = false;
        }
        if (empresaSeleccionada == null || empresa.isEmpty()) {
            mostrarErrorCampo(lblErrorEmpresa, "Selecciona una empresa.");
            valido = false;
        }
        if (fecha == null) {
            mostrarErrorCampo(lblErrorFecha, "Selecciona una fecha válida.");
            valido = false;
        }

        // Validación opcional del campo visual txtSalario
        String salarioStr = txtSalario.getText() != null ? txtSalario.getText().trim() : "";
        if (!salarioStr.isEmpty()) {
            try {
                Double.parseDouble(salarioStr.replace(",", "."));
            } catch (NumberFormatException e) {
                bannerErrorGeneral.setVisible(true);
                bannerErrorGeneral.setManaged(true);
                return;
            }
        }

        if (!valido) {
            bannerErrorGeneral.setVisible(true);
            bannerErrorGeneral.setManaged(true);
            return;
        }

        EstadoCandidatura estado = obtenerEstadoSeleccionado();
        String enlace = txtEnlace.getText() != null ? txtEnlace.getText().trim() : "";
        String notas = txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "";

        try {
            if (candidaturaEditar == null) {
                Candidatura nueva = new Candidatura(
                        0L, titulo, empresa, estado, fecha, enlace, notas
                );
                candidaturaDAO.anhadir(nueva);
            } else {
                Candidatura actualizada = new Candidatura(
                        candidaturaEditar.id(), titulo, empresa, estado, fecha, enlace, notas
                );
                candidaturaDAO.modificar(actualizada);
            }
            cambiarVista("/listado.fxml", event);
        } catch (Exception e) {
            e.printStackTrace();
            bannerErrorGeneral.setVisible(true);
            bannerErrorGeneral.setManaged(true);
        }
    }

    private EstadoCandidatura obtenerEstadoSeleccionado() {
        Toggle seleccionado = grupoEstado.getSelectedToggle();
        if (seleccionado == btnEstadoEntrevista) return EstadoCandidatura.ENTREVISTA;
        if (seleccionado == btnEstadoRechazado) return EstadoCandidatura.RECHAZADO;
        if (seleccionado == btnEstadoAceptado) return EstadoCandidatura.ACEPTADO;
        return EstadoCandidatura.PENDIENTE;
    }

    private void ocultarErrores() {
        bannerErrorGeneral.setVisible(false);
        bannerErrorGeneral.setManaged(false);
        lblErrorTitulo.setVisible(false);
        lblErrorTitulo.setManaged(false);
        lblErrorEmpresa.setVisible(false);
        lblErrorEmpresa.setManaged(false);
        lblErrorFecha.setVisible(false);
        lblErrorFecha.setManaged(false);
    }

    private void mostrarErrorCampo(Label label, String mensaje) {
        label.setText(mensaje);
        label.setVisible(true);
        label.setManaged(true);
    }
}
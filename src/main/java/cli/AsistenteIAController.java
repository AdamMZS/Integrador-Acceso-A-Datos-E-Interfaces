package cli;

import Services.OllamaService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Oferta;

public class AsistenteIAController {

    @FXML private ImageView iconIA;
    @FXML private Label lblSubtituloIA;
    @FXML private TextArea txtCartaGenerada;
    @FXML private VBox panelCargando;
    @FXML private HBox bannerErrorIA;
    @FXML private Label lblErrorIA;

    @FXML private Button btnCerrar;
    @FXML private Button btnRegenerar;
    @FXML private Button btnCopiar;

    private OllamaService ollamaService;
    private Oferta ofertaActual;
    private Task<String> tareaActual;

    @FXML
    public void initialize() {
        // Modelo por defecto; puedes inyectar tu propio OllamaService con setOllamaService(...)
        this.ollamaService = new OllamaService("llama3.2");
        mostrarCargando(false);
        ocultarError();
    }

    public void setOllamaService(OllamaService ollamaService) {
        if (ollamaService != null) {
            this.ollamaService = ollamaService;
        }
    }

    public void setOferta(Oferta oferta) {
        this.ofertaActual = oferta;
        if (oferta != null) {
            String empresa = (oferta.getEmpresa() != null && oferta.getEmpresa().getNombre() != null)
                    ? oferta.getEmpresa().getNombre()
                    : "la empresa";
            lblSubtituloIA.setText("Generada localmente con Ollama para " + oferta.getTitulo() + " en " + empresa);
            generarCartaAsync();
        } else {
            lblSubtituloIA.setText("Generada localmente con Ollama para tu candidatura");
        }
    }

    @FXML
    private void regenerar() {
        if (ofertaActual == null) {
            mostrarError("No hay ninguna candidatura seleccionada para generar la carta.");
            return;
        }
        generarCartaAsync();
    }

    @FXML
    private void copiarPortapapeles() {
        String texto = txtCartaGenerada.getText();
        if (texto == null || texto.isBlank()) {
            return;
        }
        ClipboardContent contenido = new ClipboardContent();
        contenido.putString(texto);
        Clipboard.getSystemClipboard().setContent(contenido);
    }

    @FXML
    private void cerrar() {
        if (tareaActual != null && tareaActual.isRunning()) {
            tareaActual.cancel();
        }
        Stage stage = (Stage) btnCerrar.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    private void generarCartaAsync() {
        if (tareaActual != null && tareaActual.isRunning()) {
            tareaActual.cancel();
        }

        ocultarError();
        mostrarCargando(true);
        setControlesDeshabilitados(true);

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return ollamaService.generarCartaPresentacion(ofertaActual);
            }
        };

        task.setOnSucceeded(event -> {
            mostrarCargando(false);
            setControlesDeshabilitados(false);
            txtCartaGenerada.setText(task.getValue());
        });

        task.setOnFailed(event -> {
            mostrarCargando(false);
            setControlesDeshabilitados(false);
            Throwable ex = task.getException();
            String mensaje = (ex != null && ex.getMessage() != null && !ex.getMessage().isBlank())
                    ? ex.getMessage()
                    : "No se pudo conectar con Ollama. Asegúrate de que el servidor local está iniciado.";
            mostrarError(mensaje);
        });

        task.setOnCancelled(event -> {
            mostrarCargando(false);
            setControlesDeshabilitados(false);
        });

        this.tareaActual = task;
        Thread hilo = new Thread(task, "ollama-carta-task");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void mostrarCargando(boolean visible) {
        panelCargando.setVisible(visible);
        panelCargando.setManaged(visible);
    }

    private void mostrarError(String mensaje) {
        lblErrorIA.setText(mensaje);
        bannerErrorIA.setVisible(true);
        bannerErrorIA.setManaged(true);
    }

    private void ocultarError() {
        bannerErrorIA.setVisible(false);
        bannerErrorIA.setManaged(false);
    }

    private void setControlesDeshabilitados(boolean deshabilitados) {
        btnRegenerar.setDisable(deshabilitados);
        btnCopiar.setDisable(deshabilitados);
        txtCartaGenerada.setEditable(!deshabilitados);
    }
}
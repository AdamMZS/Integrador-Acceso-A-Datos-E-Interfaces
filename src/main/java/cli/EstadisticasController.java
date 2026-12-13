package cli;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class EstadisticasController {

    // --- Menú lateral ---
    @FXML private Button btnNavInicio;
    @FXML private Button btnNavCandidaturas;
    @FXML private Button btnNavAnadir;
    @FXML private Button btnNavEmpresas;
    @FXML private Button btnNavContactos;
    @FXML private Button btnNavEstadisticas;

    // --- Tarjetas KPI ---
    @FXML private Label lblTotalCandidaturas;
    @FXML private Label lblPorcentajeExito;
    @FXML private Label lblEnEntrevista;

    // --- Gráficos ---
    @FXML private BarChart<String, Number> chartOfertasEmpresa;
    @FXML private BarChart<String, Number> chartOfertasMes;

    private final ObservableList<CandidaturaResumen> candidaturas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarNavegacion();
        cargarDatosEjemplo();
        actualizarEstadisticas();
    }

    private void configurarNavegacion() {
        btnNavInicio.setOnAction(e -> navegarA("inicio.fxml"));
        btnNavCandidaturas.setOnAction(e -> navegarA("listado.fxml"));
        btnNavAnadir.setOnAction(e -> navegarA("anadir_candidatura.fxml"));
        btnNavEmpresas.setOnAction(e -> navegarA("empresas.fxml"));
        btnNavContactos.setOnAction(e -> navegarA("contactos.fxml"));
        btnNavEstadisticas.setOnAction(e -> actualizarEstadisticas());
    }

    public void setCandidaturas(List<CandidaturaResumen> nuevasCandidaturas) {
        candidaturas.setAll(nuevasCandidaturas);
        actualizarEstadisticas();
    }

    private void actualizarEstadisticas() {
        int total = candidaturas.size();
        long aceptadas = candidaturas.stream()
                .filter(c -> c.getEstado() != null && c.getEstado().equalsIgnoreCase("aceptado"))
                .count();
        long enEntrevista = candidaturas.stream()
                .filter(c -> c.getEstado() != null && c.getEstado().equalsIgnoreCase("entrevista"))
                .count();

        double porcentajeExito = total == 0 ? 0.0 : (aceptadas * 100.0) / total;

        lblTotalCandidaturas.setText(String.valueOf(total));
        lblPorcentajeExito.setText(String.format(Locale.US, "%.1f%%", porcentajeExito));
        lblEnEntrevista.setText(String.valueOf(enEntrevista));

        actualizarGraficoEmpresas();
        actualizarGraficoMeses();
    }

    private void actualizarGraficoEmpresas() {
        Map<String, Integer> conteoPorEmpresa = new TreeMap<>();
        for (CandidaturaResumen c : candidaturas) {
            String empresa = (c.getEmpresa() == null || c.getEmpresa().isBlank()) ? "Sin empresa" : c.getEmpresa().trim();
            conteoPorEmpresa.merge(empresa, 1, Integer::sum);
        }

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ofertas");
        conteoPorEmpresa.forEach((empresa, cantidad) ->
                serie.getData().add(new XYChart.Data<>(empresa, cantidad)));

        chartOfertasEmpresa.getData().setAll(serie);
    }

    private void actualizarGraficoMeses() {
        Map<YearMonth, Integer> conteoPorMes = new TreeMap<>();
        for (CandidaturaResumen c : candidaturas) {
            if (c.getFechaPostulacion() != null) {
                YearMonth ym = YearMonth.from(c.getFechaPostulacion());
                conteoPorMes.merge(ym, 1, Integer::sum);
            }
        }

        DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MM/yyyy");
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ofertas");
        conteoPorMes.forEach((ym, cantidad) ->
                serie.getData().add(new XYChart.Data<>(ym.format(formatoMes), cantidad)));

        chartOfertasMes.getData().setAll(serie);
    }

    private void navegarA(String archivoFxml) {
        try {
            URL url = getClass().getResource(archivoFxml);
            if (url == null) {
                url = getClass().getResource("/" + archivoFxml);
            }
            if (url == null) {
                throw new IOException("No encontrado: " + archivoFxml);
            }
            Parent root = FXMLLoader.load(url);
            Stage stage = (Stage) lblTotalCandidaturas.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Navegación");
            alert.setHeaderText(null);
            alert.setContentText("No se pudo cargar la vista: " + archivoFxml);
            alert.showAndWait();
        }
    }

    private void cargarDatosEjemplo() {
        candidaturas.setAll(
                new CandidaturaResumen("Indra Sistemas", "aceptado", LocalDate.now().minusMonths(2)),
                new CandidaturaResumen("Accenture", "entrevista", LocalDate.now().minusMonths(1)),
                new CandidaturaResumen("NTT Data", "pendiente", LocalDate.now().minusMonths(1)),
                new CandidaturaResumen("BBVA", "rechazado", LocalDate.now())
        );
    }

    public static class CandidaturaResumen {
        private final String empresa;
        private final String estado;
        private final LocalDate fechaPostulacion;

        public CandidaturaResumen(String empresa, String estado, LocalDate fechaPostulacion) {
            this.empresa = empresa;
            this.estado = estado;
            this.fechaPostulacion = fechaPostulacion;
        }

        public String getEmpresa() { return empresa; }
        public String getEstado() { return estado; }
        public LocalDate getFechaPostulacion() { return fechaPostulacion; }
    }
}
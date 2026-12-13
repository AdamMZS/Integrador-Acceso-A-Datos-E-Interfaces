package Services;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;
import model.Oferta;

public class OllamaService {

    private static final String OLLAMA_HOST = "http://localhost:11434";
    private final Ollama ollama;
    private final String modelo;

    public OllamaService(String modelo) {
        this.ollama = new Ollama(OLLAMA_HOST);
        this.ollama.setRequestTimeoutSeconds(60);
        this.modelo = modelo;
    }

    public boolean estaDisponible() {
        try {
            return ollama.ping();
        } catch (Exception e) {
            return false;
        }
    }

    public String generarCartaPresentacion(Oferta oferta) throws Exception {
        if (!estaDisponible()) {
            throw new IllegalStateException("No se pudo conectar con Ollama en " + OLLAMA_HOST + ". Asegúrate de que esté ejecutándose.");
        }

        String empresa = oferta.getEmpresa() != null ? oferta.getEmpresa().getNombre() : "la empresa";
        String sector = (oferta.getEmpresa() != null && oferta.getEmpresa().getSector() != null)
                ? oferta.getEmpresa().getSector() : "No especificado";
        String descripcion = oferta.getDescripcion() != null ? oferta.getDescripcion() : "Sin descripción detallada";

        String prompt = String.format(
                "Redacta una carta de presentación profesional y concisa en español para el puesto de '%s' " +
                        "en la empresa '%s' (sector: %s). Descripción: %s. " +
                        "Devuelve únicamente el texto de la carta listo para copiar y enviar.",
                oferta.getTitulo(), empresa, sector, descripcion
        );

        OllamaGenerateRequest request = OllamaGenerateRequest.builder()
                .withModel(modelo)
                .withPrompt(prompt)
                .build();

        OllamaResult result = ollama.generate(request, null);
        return result.getResponse();
    }
}
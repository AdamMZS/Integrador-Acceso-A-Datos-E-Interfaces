package Services;

import Repository.OfertaRepository;
import model.EstadoCandidatura;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EstadisticaService {

    private final OfertaRepository ofertaRepository;

    public EstadisticaService(OfertaRepository ofertaRepository) {
        this.ofertaRepository = ofertaRepository;
    }

    public Map<String, Long> obtenerOfertasPorEmpresa() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        for (Object[] fila : ofertaRepository.contarOfertasPorEmpresa()) {
            String empresa = (String) fila[0];
            Long total = ((Number) fila[1]).longValue();
            resultado.put(empresa, total);
        }
        return resultado;
    }

    public double calcularPorcentajeExito(EstadoCandidatura estadoExito) {
        List<Object[]> filas = ofertaRepository.contarOfertasPorEstado();
        long total = 0;
        long exitosas = 0;

        for (Object[] fila : filas) {
            EstadoCandidatura estado = (EstadoCandidatura) fila[0];
            long cantidad = ((Number) fila[1]).longValue();
            total += cantidad;
            if (estado == estadoExito) {
                exitosas += cantidad;
            }
        }
        return total == 0 ? 0.0 : (exitosas * 100.0) / total;
    }

    public Map<String, Long> obtenerOfertasPorMes() {
        Map<String, Long> resultado = new LinkedHashMap<>();
        for (Object[] fila : ofertaRepository.contarOfertasPorMes()) {
            int anio = ((Number) fila[0]).intValue();
            int mes = ((Number) fila[1]).intValue();
            long total = ((Number) fila[2]).longValue();
            String etiqueta = String.format("%d-%02d", anio, mes);
            resultado.put(etiqueta, total);
        }
        return resultado;
    }
}
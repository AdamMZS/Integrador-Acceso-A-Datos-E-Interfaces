package Repository;

import model.EstadoCandidatura;
import model.Oferta;
import java.util.List;

public interface OfertaRepository extends Repository<Oferta, Long> {

    void deleteById(Long id);

    List<Oferta> filtrar(String nombreEmpresa, EstadoCandidatura estado, Double salarioMinimo);

    List<Object[]> contarOfertasPorEmpresa();

    List<Object[]> contarOfertasPorEstado();

    List<Object[]> contarOfertasPorMes();
}
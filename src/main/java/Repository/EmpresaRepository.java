package Repository;

import model.Empresa;
import java.util.Optional;

public interface EmpresaRepository extends Repository<Empresa, Long> {
    Optional<Empresa> findByNombre(String nombre);
}
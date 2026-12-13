package Services;

import Repository.EmpresaRepository;
import Repository.OfertaRepository;
import model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class OfertaService {

    private final OfertaRepository ofertaRepository;
    private final EmpresaRepository empresaRepository;

    public OfertaService(OfertaRepository ofertaRepository, EmpresaRepository empresaRepository) {
        this.ofertaRepository = ofertaRepository;
        this.empresaRepository = empresaRepository;
    }

    public Oferta guardarOferta(String titulo, String nombreEmpresa, String sector,
                                EstadoCandidatura estado, LocalDate fechaPostulacion,
                                String enlace, String descripcion, Double salario) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la oferta es obligatorio.");
        }
        if (nombreEmpresa == null || nombreEmpresa.isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }

        Empresa empresa = empresaRepository.findByNombre(nombreEmpresa)
                .orElseGet(() -> {
                    Empresa nueva = new Empresa();
                    nueva.setNombre(nombreEmpresa.trim());
                    nueva.setSector(sector);
                    nueva.setFechaRegistro(LocalDate.now());
                    return empresaRepository.save(nueva);
                });

        Oferta oferta = Oferta.builder()
                .titulo(titulo.trim())
                .empresa(empresa)
                .estado(estado != null ? estado : EstadoCandidatura.PENDIENTE)
                .fechaPostulacion(fechaPostulacion != null ? fechaPostulacion : LocalDate.now())
                .enlace(enlace)
                .descripcion(descripcion)
                .salario(salario)
                .build();

        return ofertaRepository.save(oferta);
    }

    public Oferta actualizarOferta(Oferta oferta) {
        return ofertaRepository.save(oferta);
    }

    public void eliminarOferta(Oferta oferta) {
        ofertaRepository.delete(oferta);
    }

    public List<Oferta> obtenerTodas() {
        return ofertaRepository.findAll();
    }

    public Optional<Oferta> buscarPorId(Long id) {
        return ofertaRepository.findById(id);
    }

    public List<Oferta> filtrar(String nombreEmpresa, EstadoCandidatura estado, Double salarioMinimo) {
        return ofertaRepository.filtrar(nombreEmpresa, estado, salarioMinimo);
    }

    public Oferta agregarNota(Oferta oferta, String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido de la nota no puede estar vacío.");
        }
        Nota nota = new Nota(oferta, contenido.trim(), LocalDate.now());
        oferta.getNotas().add(nota);
        return ofertaRepository.save(oferta);
    }

    public Oferta agregarEntrevista(Oferta oferta, LocalDate fecha, String tipo, String notas, String resultado) {
        Entrevista entrevista = new Entrevista(oferta, fecha, tipo, notas, resultado);
        oferta.getEntrevistas().add(entrevista);
        return ofertaRepository.save(oferta);
    }
}
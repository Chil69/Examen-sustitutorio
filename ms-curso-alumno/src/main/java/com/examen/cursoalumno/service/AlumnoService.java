package com.examen.cursoalumno.service;

import com.examen.cursoalumno.dto.AlumnoDTO;
import com.examen.cursoalumno.dto.PerfilAlumnoDTO;
import com.examen.cursoalumno.entity.Alumno;
import com.examen.cursoalumno.entity.PerfilAlumno;
import com.examen.cursoalumno.exception.DuplicadoException;
import com.examen.cursoalumno.exception.RecursoNoEncontradoException;
import com.examen.cursoalumno.repository.AlumnoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlumnoService {

    private final AlumnoRepository repo;

    public AlumnoService(AlumnoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<AlumnoDTO> listar() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AlumnoDTO obtener(Long id) {
        Alumno a = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Alumno " + id + " no existe"));
        return toDto(a);
    }

    @Transactional
    public AlumnoDTO crear(AlumnoDTO dto) {
        if (repo.existsByCodigo(dto.getCodigo())) {
            throw new DuplicadoException("Ya existe un alumno con codigo " + dto.getCodigo());
        }
        Alumno a = new Alumno();
        a.setCodigo(dto.getCodigo());
        a.setNombres(dto.getNombres());
        a.setApellidos(dto.getApellidos());
        a.setEmail(dto.getEmail());
        if (dto.getPerfil() != null) {
            a.setPerfil(mapPerfil(dto.getPerfil()));
        }
        return toDto(repo.save(a));
    }

    @Transactional
    public AlumnoDTO actualizar(Long id, AlumnoDTO dto) {
        Alumno a = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Alumno " + id + " no existe"));
        a.setNombres(dto.getNombres());
        a.setApellidos(dto.getApellidos());
        a.setEmail(dto.getEmail());

        if (dto.getPerfil() != null) {
            if (a.getPerfil() == null) {
                a.setPerfil(mapPerfil(dto.getPerfil()));
            } else {
                PerfilAlumno p = a.getPerfil();
                p.setDireccion(dto.getPerfil().getDireccion());
                p.setTelefono(dto.getPerfil().getTelefono());
                p.setFechaNacimiento(dto.getPerfil().getFechaNacimiento());
                p.setCarrera(dto.getPerfil().getCarrera());
            }
        }
        return toDto(repo.save(a));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repo.existsById(id)) throw new RecursoNoEncontradoException("Alumno " + id + " no existe");
        repo.deleteById(id);
    }

    private PerfilAlumno mapPerfil(PerfilAlumnoDTO p) {
        return PerfilAlumno.builder()
                .direccion(p.getDireccion())
                .telefono(p.getTelefono())
                .fechaNacimiento(p.getFechaNacimiento())
                .carrera(p.getCarrera())
                .build();
    }

    private AlumnoDTO toDto(Alumno a) {
        PerfilAlumnoDTO pd = null;
        if (a.getPerfil() != null) {
            PerfilAlumno p = a.getPerfil();
            pd = new PerfilAlumnoDTO(p.getId(), p.getDireccion(), p.getTelefono(), p.getFechaNacimiento(), p.getCarrera());
        }
        return AlumnoDTO.builder()
                .id(a.getId())
                .codigo(a.getCodigo())
                .nombres(a.getNombres())
                .apellidos(a.getApellidos())
                .email(a.getEmail())
                .perfil(pd)
                .build();
    }
}

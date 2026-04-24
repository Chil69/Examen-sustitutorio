package com.examen.cursoalumno.service;

import com.examen.cursoalumno.dto.CursoDTO;
import com.examen.cursoalumno.entity.Categoria;
import com.examen.cursoalumno.entity.Curso;
import com.examen.cursoalumno.exception.DuplicadoException;
import com.examen.cursoalumno.exception.RecursoNoEncontradoException;
import com.examen.cursoalumno.repository.CategoriaRepository;
import com.examen.cursoalumno.repository.CursoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CursoService {

    private final CursoRepository cursoRepo;
    private final CategoriaRepository catRepo;

    public CursoService(CursoRepository cursoRepo, CategoriaRepository catRepo) {
        this.cursoRepo = cursoRepo;
        this.catRepo = catRepo;
    }

    @Transactional(readOnly = true)
    public List<CursoDTO> listar() {
        return cursoRepo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CursoDTO obtener(Long id) {
        Curso c = cursoRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Curso " + id + " no existe"));
        return toDto(c);
    }

    @Transactional
    public CursoDTO crear(CursoDTO dto) {
        if (cursoRepo.existsByCodigo(dto.getCodigo())) {
            throw new DuplicadoException("Ya existe un curso con codigo " + dto.getCodigo());
        }
        Curso c = new Curso();
        c.setCodigo(dto.getCodigo());
        c.setNombre(dto.getNombre());
        c.setCreditos(dto.getCreditos());
        c.setDescripcion(dto.getDescripcion());

        if (dto.getCategoriaIds() != null && !dto.getCategoriaIds().isEmpty()) {
            Set<Categoria> cats = new HashSet<>(catRepo.findAllById(dto.getCategoriaIds()));
            c.setCategorias(cats);
        }
        return toDto(cursoRepo.save(c));
    }

    @Transactional
    public CursoDTO actualizar(Long id, CursoDTO dto) {
        Curso c = cursoRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Curso " + id + " no existe"));
        c.setNombre(dto.getNombre());
        c.setCreditos(dto.getCreditos());
        c.setDescripcion(dto.getDescripcion());

        if (dto.getCategoriaIds() != null) {
            Set<Categoria> cats = new HashSet<>(catRepo.findAllById(dto.getCategoriaIds()));
            c.setCategorias(cats);
        }
        return toDto(cursoRepo.save(c));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!cursoRepo.existsById(id)) throw new RecursoNoEncontradoException("Curso " + id + " no existe");
        cursoRepo.deleteById(id);
    }

    private CursoDTO toDto(Curso c) {
        Set<Long> ids = c.getCategorias() == null ? new HashSet<>() :
                c.getCategorias().stream().map(Categoria::getId).collect(Collectors.toSet());

        return CursoDTO.builder()
                .id(c.getId())
                .codigo(c.getCodigo())
                .nombre(c.getNombre())
                .creditos(c.getCreditos())
                .descripcion(c.getDescripcion())
                .categoriaIds(ids)
                .build();
    }
}

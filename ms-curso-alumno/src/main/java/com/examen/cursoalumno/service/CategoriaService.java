package com.examen.cursoalumno.service;

import com.examen.cursoalumno.dto.CategoriaDTO;
import com.examen.cursoalumno.entity.Categoria;
import com.examen.cursoalumno.exception.RecursoNoEncontradoException;
import com.examen.cursoalumno.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaService(CategoriaRepository r) { this.repo = r; }

    public List<CategoriaDTO> listar() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public CategoriaDTO obtener(Long id) {
        Categoria c = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoria " + id + " no existe"));
        return toDto(c);
    }

    public CategoriaDTO crear(CategoriaDTO dto) {
        Categoria c = new Categoria();
        c.setNombre(dto.getNombre());
        c.setDescripcion(dto.getDescripcion());
        return toDto(repo.save(c));
    }

    public CategoriaDTO actualizar(Long id, CategoriaDTO dto) {
        Categoria c = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoria " + id + " no existe"));
        c.setNombre(dto.getNombre());
        c.setDescripcion(dto.getDescripcion());
        return toDto(repo.save(c));
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) throw new RecursoNoEncontradoException("Categoria " + id + " no existe");
        repo.deleteById(id);
    }

    private CategoriaDTO toDto(Categoria c) {
        return new CategoriaDTO(c.getId(), c.getNombre(), c.getDescripcion());
    }
}

package com.examen.matricula.service;

import com.examen.matricula.dto.DescuentoDTO;
import com.examen.matricula.entity.Descuento;
import com.examen.matricula.exception.ConflictoException;
import com.examen.matricula.exception.NotFoundException;
import com.examen.matricula.repository.DescuentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DescuentoService {

    private final DescuentoRepository repo;

    public DescuentoService(DescuentoRepository repo) {
        this.repo = repo;
    }

    public List<DescuentoDTO> listar() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public DescuentoDTO obtener(Long id) {
        Descuento d = repo.findById(id).orElseThrow(() -> new NotFoundException("Descuento " + id + " no existe"));
        return toDto(d);
    }

    public DescuentoDTO crear(DescuentoDTO dto) {
        if (repo.existsByCodigo(dto.getCodigo())) {
            throw new ConflictoException("Descuento con codigo " + dto.getCodigo() + " ya existe");
        }
        Descuento d = new Descuento();
        d.setCodigo(dto.getCodigo());
        d.setNombre(dto.getNombre());
        d.setPorcentaje(dto.getPorcentaje());
        d.setDescripcion(dto.getDescripcion());
        return toDto(repo.save(d));
    }

    public DescuentoDTO actualizar(Long id, DescuentoDTO dto) {
        Descuento d = repo.findById(id).orElseThrow(() -> new NotFoundException("Descuento " + id + " no existe"));
        d.setNombre(dto.getNombre());
        d.setPorcentaje(dto.getPorcentaje());
        d.setDescripcion(dto.getDescripcion());
        return toDto(repo.save(d));
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Descuento " + id + " no existe");
        repo.deleteById(id);
    }

    private DescuentoDTO toDto(Descuento d) {
        return DescuentoDTO.builder()
                .id(d.getId())
                .codigo(d.getCodigo())
                .nombre(d.getNombre())
                .porcentaje(d.getPorcentaje())
                .descripcion(d.getDescripcion())
                .build();
    }
}

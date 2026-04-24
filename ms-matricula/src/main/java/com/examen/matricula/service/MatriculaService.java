package com.examen.matricula.service;

import com.examen.matricula.client.CursoAlumnoClient;
import com.examen.matricula.dto.*;
import com.examen.matricula.entity.Comprobante;
import com.examen.matricula.entity.Descuento;
import com.examen.matricula.entity.Matricula;
import com.examen.matricula.exception.ConflictoException;
import com.examen.matricula.exception.NotFoundException;
import com.examen.matricula.repository.DescuentoRepository;
import com.examen.matricula.repository.MatriculaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepo;
    private final DescuentoRepository descuentoRepo;
    private final CursoAlumnoClient client;

    public MatriculaService(MatriculaRepository m, DescuentoRepository d, CursoAlumnoClient c) {
        this.matriculaRepo = m;
        this.descuentoRepo = d;
        this.client = c;
    }

    @Transactional(readOnly = true)
    public List<MatriculaDTO> listar() {
        return matriculaRepo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MatriculaDTO obtener(Long id) {
        Matricula m = matriculaRepo.findById(id).orElseThrow(() -> new NotFoundException("Matricula " + id + " no existe"));
        MatriculaDTO dto = toDto(m);
        enriquecer(dto);
        return dto;
    }

    @Transactional
    public MatriculaDTO crear(MatriculaDTO dto) {
        if (matriculaRepo.existsByCodigoMatricula(dto.getCodigoMatricula())) {
            throw new ConflictoException("Ya existe una matricula con codigo " + dto.getCodigoMatricula());
        }

        // valida alumno via feign
        AlumnoInfoDTO alumno = client.obtenerAlumno(dto.getIdAlumno());

        // valida que cada curso exista en ms-curso-alumno
        List<CursoInfoDTO> cursos = new ArrayList<>();
        if (dto.getCursoIds() != null) {
            for (Long idCurso : dto.getCursoIds()) {
                cursos.add(client.obtenerCurso(idCurso));
            }
        }

        Matricula m = new Matricula();
        m.setCodigoMatricula(dto.getCodigoMatricula());
        m.setIdAlumno(alumno.getId());
        m.setFecha(dto.getFecha() != null ? dto.getFecha() : LocalDate.now());
        m.setCiclo(dto.getCiclo());
        m.setEstado(dto.getEstado() != null ? dto.getEstado() : "REGISTRADA");
        m.setCursoIds(dto.getCursoIds() != null ? new ArrayList<>(dto.getCursoIds()) : new ArrayList<>());

        if (dto.getComprobante() != null) {
            m.setComprobante(mapComprobante(dto.getComprobante()));
        }

        if (dto.getDescuentoIds() != null && !dto.getDescuentoIds().isEmpty()) {
            Set<Descuento> ds = new HashSet<>(descuentoRepo.findAllById(dto.getDescuentoIds()));
            m.setDescuentos(ds);
        }

        Matricula guardada = matriculaRepo.save(m);
        MatriculaDTO res = toDto(guardada);
        res.setAlumno(alumno);
        res.setCursos(cursos);
        return res;
    }

    @Transactional
    public MatriculaDTO actualizar(Long id, MatriculaDTO dto) {
        Matricula m = matriculaRepo.findById(id).orElseThrow(() -> new NotFoundException("Matricula " + id + " no existe"));

        m.setCiclo(dto.getCiclo());
        m.setEstado(dto.getEstado());
        if (dto.getFecha() != null) m.setFecha(dto.getFecha());

        if (dto.getCursoIds() != null) {
            // validamos que los nuevos cursos existan
            for (Long idCurso : dto.getCursoIds()) {
                client.obtenerCurso(idCurso);
            }
            m.setCursoIds(new ArrayList<>(dto.getCursoIds()));
        }

        if (dto.getComprobante() != null) {
            if (m.getComprobante() == null) {
                m.setComprobante(mapComprobante(dto.getComprobante()));
            } else {
                Comprobante cmp = m.getComprobante();
                cmp.setNumero(dto.getComprobante().getNumero());
                cmp.setMonto(dto.getComprobante().getMonto());
                cmp.setMetodoPago(dto.getComprobante().getMetodoPago());
                cmp.setObservacion(dto.getComprobante().getObservacion());
            }
        }

        if (dto.getDescuentoIds() != null) {
            Set<Descuento> ds = new HashSet<>(descuentoRepo.findAllById(dto.getDescuentoIds()));
            m.setDescuentos(ds);
        }

        return toDto(matriculaRepo.save(m));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!matriculaRepo.existsById(id)) throw new NotFoundException("Matricula " + id + " no existe");
        matriculaRepo.deleteById(id);
    }

    private void enriquecer(MatriculaDTO dto) {
        try {
            dto.setAlumno(client.obtenerAlumno(dto.getIdAlumno()));
        } catch (Exception ignored) {}
        if (dto.getCursoIds() != null) {
            List<CursoInfoDTO> lista = new ArrayList<>();
            for (Long idc : dto.getCursoIds()) {
                try { lista.add(client.obtenerCurso(idc)); } catch (Exception ignored) {}
            }
            dto.setCursos(lista);
        }
    }

    private Comprobante mapComprobante(ComprobanteDTO c) {
        return Comprobante.builder()
                .numero(c.getNumero())
                .monto(c.getMonto())
                .metodoPago(c.getMetodoPago())
                .observacion(c.getObservacion())
                .build();
    }

    private MatriculaDTO toDto(Matricula m) {
        ComprobanteDTO cd = null;
        if (m.getComprobante() != null) {
            Comprobante c = m.getComprobante();
            cd = new ComprobanteDTO(c.getId(), c.getNumero(), c.getMonto(), c.getMetodoPago(), c.getObservacion());
        }

        Set<Long> descIds = m.getDescuentos() == null ? new HashSet<>() :
                m.getDescuentos().stream().map(Descuento::getId).collect(Collectors.toSet());

        return MatriculaDTO.builder()
                .id(m.getId())
                .codigoMatricula(m.getCodigoMatricula())
                .idAlumno(m.getIdAlumno())
                .fecha(m.getFecha())
                .ciclo(m.getCiclo())
                .estado(m.getEstado())
                .comprobante(cd)
                .cursoIds(m.getCursoIds() != null ? new ArrayList<>(m.getCursoIds()) : new ArrayList<>())
                .descuentoIds(descIds)
                .build();
    }
}

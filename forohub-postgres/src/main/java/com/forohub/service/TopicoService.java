package com.forohub.service;

import com.forohub.dto.TopicoCreateDTO;
import com.forohub.dto.TopicoDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TopicoService {
    Page<TopicoDTO> listar(Pageable pageable);
    TopicoDTO obtener(Long id);
    TopicoDTO crear(TopicoCreateDTO dto, String autorEmail);
    TopicoDTO actualizar(Long id, TopicoCreateDTO dto);
    void eliminar(Long id);
}

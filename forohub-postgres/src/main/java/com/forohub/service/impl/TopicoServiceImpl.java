package com.forohub.service.impl;

import com.forohub.dto.TopicoCreateDTO;
import com.forohub.dto.TopicoDTO;
import com.forohub.model.Curso;
import com.forohub.model.Topico;
import com.forohub.model.Usuario;
import com.forohub.repository.CursoRepository;
import com.forohub.repository.TopicoRepository;
import com.forohub.repository.UsuarioRepository;
import com.forohub.service.TopicoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class TopicoServiceImpl implements TopicoService {

    private final TopicoRepository topicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;

    public TopicoServiceImpl(TopicoRepository topicoRepository, UsuarioRepository usuarioRepository, CursoRepository cursoRepository) {
        this.topicoRepository = topicoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
    }

    @Override
    public Page<TopicoDTO> listar(Pageable pageable) {
        return topicoRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    public TopicoDTO obtener(Long id) {
        Topico t = topicoRepository.findById(id).orElseThrow(() -> new RuntimeException("Topico no encontrado"));
        return toDTO(t);
    }

    @Override
    public TopicoDTO crear(TopicoCreateDTO dto, String autorEmail) {
        Usuario autor = usuarioRepository.findByEmail(autorEmail).orElseThrow(() -> new RuntimeException("Autor no encontrado"));
        Curso curso = cursoRepository.findById(dto.getCursoId()).orElseThrow(() -> new RuntimeException("Curso no encontrado"));
        Topico t = new Topico(dto.getTitulo(), dto.getMensaje(), autor, curso);
        Topico saved = topicoRepository.save(t);
        return toDTO(saved);
    }

    @Override
    public TopicoDTO actualizar(Long id, TopicoCreateDTO dto) {
        Topico t = topicoRepository.findById(id).orElseThrow(() -> new RuntimeException("Topico no encontrado"));
        t.setTitulo(dto.getTitulo());
        t.setMensaje(dto.getMensaje());
        Curso curso = cursoRepository.findById(dto.getCursoId()).orElseThrow(() -> new RuntimeException("Curso no encontrado"));
        t.setCurso(curso);
        topicoRepository.save(t);
        return toDTO(t);
    }

    @Override
    public void eliminar(Long id) {
        Topico t = topicoRepository.findById(id).orElseThrow(() -> new RuntimeException("Topico no encontrado"));
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : null;
        if (username == null) throw new RuntimeException("No autenticado");

        Usuario current = usuarioRepository.findByEmail(username).orElseThrow(() -> new RuntimeException("Usuario actual no encontrado"));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(current.getRole());
        boolean isAutor = t.getAutor() != null && current.getEmail().equalsIgnoreCase(t.getAutor().getEmail());
        if (!isAdmin && !isAutor) {
            throw new RuntimeException("No autorizado para eliminar este tópico");
        }
        topicoRepository.deleteById(id);
    }

    private TopicoDTO toDTO(Topico t) {
        return new TopicoDTO(t.getId(), t.getTitulo(), t.getMensaje(),
                t.getAutor() != null ? t.getAutor().getNombre() : null,
                t.getCurso() != null ? t.getCurso().getNombre() : null,
                t.getFechaCreacion());
    }
}

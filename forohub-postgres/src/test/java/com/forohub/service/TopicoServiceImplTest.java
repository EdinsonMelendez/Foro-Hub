package com.forohub.service;

import com.forohub.dto.TopicoCreateDTO;
import com.forohub.model.Curso;
import com.forohub.model.Topico;
import com.forohub.model.Usuario;
import com.forohub.repository.CursoRepository;
import com.forohub.repository.TopicoRepository;
import com.forohub.repository.UsuarioRepository;
import com.forohub.service.impl.TopicoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TopicoServiceImplTest {

    TopicoRepository topicoRepository;
    UsuarioRepository usuarioRepository;
    CursoRepository cursoRepository;
    TopicoServiceImpl service;

    @BeforeEach
    void setup() {
        topicoRepository = Mockito.mock(TopicoRepository.class);
        usuarioRepository = Mockito.mock(UsuarioRepository.class);
        cursoRepository = Mockito.mock(CursoRepository.class);
        service = new TopicoServiceImpl(topicoRepository, usuarioRepository, cursoRepository);
    }

    @Test
    void eliminar_noAutorYNoAdmin_debeFallar() {
        Usuario autor = new Usuario("Autor","autor@ejemplo.com","pass","USER");
        Usuario otro = new Usuario("Otro","otro@ejemplo.com","pass","USER");
        Topico topico = new Topico("t","m", autor, new Curso("c","cat"));
        when(topicoRepository.findById(1L)).thenReturn(Optional.of(topico));
        when(usuarioRepository.findByEmail("otro@ejemplo.com")).thenReturn(Optional.of(otro));

        // mock security context with otro@ejemplo.com
        SecurityContext sc = Mockito.mock(SecurityContext.class);
        SecurityContextHolder.setContext(sc);
        when(sc.getAuthentication()).thenReturn(new UsernamePasswordAuthenticationToken("otro@ejemplo.com", null));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.eliminar(1L));
        assertEquals("No autorizado para eliminar este tópico", ex.getMessage());
        verify(topicoRepository, never()).deleteById(any());
    }

    @Test
    void eliminar_autor_oAdmin_debePasar() {
        Usuario autor = new Usuario("Autor","autor@ejemplo.com","pass","USER");
        Topico topico = new Topico("t","m", autor, new Curso("c","cat"));
        when(topicoRepository.findById(2L)).thenReturn(Optional.of(topico));
        when(usuarioRepository.findByEmail("autor@ejemplo.com")).thenReturn(Optional.of(autor));

        SecurityContext sc = Mockito.mock(SecurityContext.class);
        SecurityContextHolder.setContext(sc);
        when(sc.getAuthentication()).thenReturn(new UsernamePasswordAuthenticationToken("autor@ejemplo.com", null));

        service.eliminar(2L);
        verify(topicoRepository, times(1)).deleteById(2L);
    }

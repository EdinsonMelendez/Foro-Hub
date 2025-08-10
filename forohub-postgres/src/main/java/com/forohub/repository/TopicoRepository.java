package com.forohub.repository;

import com.forohub.model.Topico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TopicoRepository extends JpaRepository<Topico, Long> {
    Page<Topico> findByCursoNombreContainingIgnoreCase(String curso, Pageable pageable);
    Page<Topico> findByAutorNombreContainingIgnoreCase(String autor, Pageable pageable);
}

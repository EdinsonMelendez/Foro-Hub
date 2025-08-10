package com.forohub.service;

import com.forohub.dto.UsuarioRegisterDTO;
import com.forohub.model.Usuario;

public interface UsuarioService {
    Usuario registrar(UsuarioRegisterDTO dto);
    Usuario findByEmail(String email);
}

package com.autoflowbilling.infrastructure.persistence.adapters;

import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.gateway.UserAuthGateway;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import com.autoflowbilling.infrastructure.persistence.entity.usuario.UsuarioEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.UsuarioPersistenceMapper;
import com.autoflowbilling.infrastructure.persistence.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioGateway {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioPersistenceMapper usuarioPersistenceMapper;
    private final UserAuthGateway userAuthGateway;

    @Override
    public List<Usuario> findAll() {
        return usuarioRepository.findAll().stream()
                .map(usuarioPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Usuario> findByRole(RoleEnum roleEnum) {
        return usuarioRepository.findByRole(roleEnum).stream()
                .map(usuarioPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Usuario> findById(Long mecanicoId) {
        return usuarioRepository.findById(mecanicoId)
                .map(usuarioPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .map(usuarioPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Usuario> findByCpfCnpj(String cpfCnpj) {
        return usuarioRepository.findByCpfCnpj(cpfCnpj)
                .map(usuarioPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Transactional
    @Override
    public Usuario save(Usuario usuario) {
        UsuarioEntity entity = usuarioPersistenceMapper.toEntity(usuario);
        UsuarioEntity saved = usuarioRepository.save(entity);
        Usuario savedUsuario = usuarioPersistenceMapper.toDomain(saved);
        userAuthGateway.save(savedUsuario);
        return savedUsuario;
    }
}

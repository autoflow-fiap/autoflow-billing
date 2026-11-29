package com.autoflowbilling.infrastructure.persistence.adapters;

import com.autoflowbilling.application.gateway.VeiculoClienteGateway;
import com.autoflowbilling.infrastructure.persistence.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VeiculoClienteRepositoryAdapter implements VeiculoClienteGateway {

    private final ClienteRepository clienteRepository;

    @Override
    public Optional<Long> findIdByCpfCnpj(String cpfCnpj) {
        return clienteRepository.findByCpfCnpj(cpfCnpj).map(cliente -> cliente.getId());
    }

    @Override
    public Optional<Long> findIdByUsuarioEmail(String email) {
        return clienteRepository.findByUsuarioEmail(email).map(cliente -> cliente.getId());
    }

}

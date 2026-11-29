package com.autoflowbilling.application.output.cliente;

import com.autoflowbilling.domain.cliente.ClienteStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record ClienteOutput(
        Long id,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        ClienteStatus status,
        List<ClienteVeiculoOutput> veiculos
) {
}

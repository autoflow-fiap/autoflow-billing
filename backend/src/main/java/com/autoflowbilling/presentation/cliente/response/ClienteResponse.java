package com.autoflowbilling.presentation.cliente.response;

import com.autoflowbilling.domain.cliente.ClienteStatus;
import com.autoflowbilling.presentation.veiculo.response.VeiculoClienteResponse;

import java.util.List;

public record ClienteResponse(
        Long id,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        ClienteStatus status,
        List<VeiculoClienteResponse> veiculos) {
}

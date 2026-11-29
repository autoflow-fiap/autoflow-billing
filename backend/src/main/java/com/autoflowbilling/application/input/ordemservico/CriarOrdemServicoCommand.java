package com.autoflowbilling.application.input.ordemservico;

import com.autoflowbilling.application.input.veiculo.VeiculoInput;

import java.util.List;

public record CriarOrdemServicoCommand(
        String cpfCnpj,
        VeiculoInput veiculo,
        List<Long> servicoIds) {
}

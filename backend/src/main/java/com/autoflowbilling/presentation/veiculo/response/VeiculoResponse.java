package com.autoflowbilling.presentation.veiculo.response;

import com.autoflowbilling.presentation.cliente.response.ClienteVeiculoResponse;

public record VeiculoResponse(
        Long id,
        String marca,
        int ano,
        String placa,
        String modelo,
        ClienteVeiculoResponse cliente
) {


}


package com.autoflowbilling.application.usecases.veiculo;

import com.autoflowbilling.application.gateway.VeiculoGateway;
import com.autoflowbilling.application.input.veiculo.PageInput;
import com.autoflowbilling.application.input.veiculo.VeiculoFiltro;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.PageOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.application.port.in.veiculo.ListarVeiculosUseCase;
import com.autoflowbilling.application.security.ClienteAutenticadoService;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ListarVeiculosUseCaseImpl implements ListarVeiculosUseCase {

    private final VeiculoGateway veiculoGateway;
    private final ClienteAutenticadoService clienteAutenticadoService;

    @Override
    public PageOutput<VeiculoOutput> execute(VeiculoInput filtro, PageInput page) {
        Long clienteId = clienteAutenticadoService.getClienteId().orElse(null);

        VeiculoFiltro filtroEfetivo = new VeiculoFiltro(
                filtro.placa(),
                filtro.marca(),
                filtro.modelo(),
                filtro.ano(),
                clienteId);

        return veiculoGateway.findAll(filtroEfetivo, page);
    }
}

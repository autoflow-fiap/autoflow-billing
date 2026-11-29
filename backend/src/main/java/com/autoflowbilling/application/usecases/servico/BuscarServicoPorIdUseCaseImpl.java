package com.autoflowbilling.application.usecases.servico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.mapper.ServicoApplicationMapper;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.port.in.servico.BuscarServicoPorIdUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class BuscarServicoPorIdUseCaseImpl implements BuscarServicoPorIdUseCase {

    private final ServicoGateway servicoGateway;

    @Override
    public ServicoOutput execute(Long id) {
        return servicoGateway.findById(id)
                .map(ServicoApplicationMapper::toOutput)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Serviço não encontrado com o ID: " + id));
    }

}

package com.autoflowbilling.application.usecases.servico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.mapper.ServicoApplicationMapper;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.port.in.servico.AtualizarServicoUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class AtualizarServicoUseCaseImpl implements AtualizarServicoUseCase {

    private final ServicoGateway servicoGateway;

    @Override
    public ServicoOutput execute(Long id, ServicoInput input) {
        var existente = servicoGateway.findById(id)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Serviço não encontrado com o ID: " + id));
        return ServicoApplicationMapper.toOutput(servicoGateway.update(
                ServicoApplicationMapper.toDomain(id, input, existente.ativo())));
    }

}

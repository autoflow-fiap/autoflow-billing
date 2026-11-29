package com.autoflowbilling.application.usecases.servico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.mapper.ServicoApplicationMapper;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.port.in.servico.CriarServicoUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class CriarServicoUseCaseImpl implements CriarServicoUseCase {

    private final ServicoGateway servicoGateway;

    @Override
    public ServicoOutput execute(ServicoInput input) {
        if (servicoGateway.existsByNomeIgnoreCase(input.nome())) {
            throw ApplicationException.conflict("Serviço já foi cadastrado");
        }

        return ServicoApplicationMapper.toOutput(
                servicoGateway.save(ServicoApplicationMapper.toDomain(input)));
    }

}

package com.autoflowbilling.application.usecases.servico;

import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.input.servico.PageInput;
import com.autoflowbilling.application.mapper.ServicoApplicationMapper;
import com.autoflowbilling.application.output.servico.PageOutput;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.port.in.servico.ListarServicosUseCase;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ListarServicosUseCaseImpl implements ListarServicosUseCase {

    private final ServicoGateway servicoGateway;

    @Override
    public PageOutput<ServicoOutput> execute(PageInput page) {
        var result = servicoGateway.findAllByAtivoTrue(page);
        return new PageOutput<>(result.content().stream()
                .map(ServicoApplicationMapper::toOutput)
                .toList(), result.page(), result.size(), result.totalElements());
    }

}

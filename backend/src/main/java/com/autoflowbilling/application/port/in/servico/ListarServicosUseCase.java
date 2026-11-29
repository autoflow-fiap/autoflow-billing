package com.autoflowbilling.application.port.in.servico;

import com.autoflowbilling.application.input.servico.PageInput;
import com.autoflowbilling.application.output.servico.PageOutput;
import com.autoflowbilling.application.output.servico.ServicoOutput;

public interface ListarServicosUseCase {
    PageOutput<ServicoOutput> execute(PageInput page);
}

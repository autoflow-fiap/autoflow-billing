package com.autoflowbilling.application.port.in.cliente;

import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;

public interface AtualizarClienteUseCase {
    ClienteOutput execute(Long id, ClienteInput input);
}

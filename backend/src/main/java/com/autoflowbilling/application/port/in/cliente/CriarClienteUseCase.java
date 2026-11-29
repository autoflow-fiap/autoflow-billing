package com.autoflowbilling.application.port.in.cliente;

import com.autoflowbilling.application.input.cliente.ClienteInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;

public interface CriarClienteUseCase {
    ClienteOutput execute(ClienteInput input);
}

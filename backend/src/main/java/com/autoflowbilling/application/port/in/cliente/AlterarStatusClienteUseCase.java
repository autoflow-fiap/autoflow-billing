package com.autoflowbilling.application.port.in.cliente;

import com.autoflowbilling.application.input.cliente.ClienteStatusInput;
import com.autoflowbilling.application.output.cliente.ClienteOutput;

public interface AlterarStatusClienteUseCase {
    ClienteOutput execute(Long id, ClienteStatusInput input);
}

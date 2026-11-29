package com.autoflowbilling.application.port.in.cliente;

import com.autoflowbilling.application.output.cliente.ClienteOutput;

public interface BuscarClientePorEmailUseCase {
    ClienteOutput execute(String email);
}

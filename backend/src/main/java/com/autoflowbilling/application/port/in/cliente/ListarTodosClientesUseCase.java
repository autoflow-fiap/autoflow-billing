package com.autoflowbilling.application.port.in.cliente;

import com.autoflowbilling.application.output.cliente.ClienteOutput;

import java.util.List;

public interface ListarTodosClientesUseCase {
    List<ClienteOutput> execute();
}

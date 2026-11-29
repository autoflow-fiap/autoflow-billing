package com.autoflowbilling.application.port.in.ordemservico;

import com.autoflowbilling.application.output.ordemservico.FinalizarDiagnosticoOutput;

public interface FinalizarDiagnosticoUseCase {
    FinalizarDiagnosticoOutput execute(String numeroOs, String emailUsuarioLogado);
}

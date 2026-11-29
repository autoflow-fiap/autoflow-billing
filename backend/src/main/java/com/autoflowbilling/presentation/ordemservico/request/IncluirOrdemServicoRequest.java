package com.autoflowbilling.presentation.ordemservico.request;

import java.util.List;

public record IncluirOrdemServicoRequest(List<ServicoSolicitadoRequest> servicosSolicitados) {
}

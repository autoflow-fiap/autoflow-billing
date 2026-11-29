package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.CurrentUserGateway;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.VeiculoClienteGateway;
import com.autoflowbilling.application.output.ordemservico.StatusOrdemServicoOutput;
import com.autoflowbilling.application.port.in.ordemservico.ConsultarStatusOrdemServicoUseCase;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.usuario.RoleEnum;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ConsultarStatusOrdemServicoUseCaseImpl implements ConsultarStatusOrdemServicoUseCase {

    private final OrdemServicoGateway ordemServicoGateway;
    private final CurrentUserGateway currentUserGateway;
    private final VeiculoClienteGateway clienteGateway;

    @Override
        public StatusOrdemServicoOutput execute(String numeroOs, String emailUsuarioAutenticado) {
        OrdemServico ordemServico = ordemServicoGateway.findByNumeroOs(numeroOs)
                .orElseThrow(() -> ApplicationException.notFound(
                        "Ordem de serviço não encontrada."
                ));

        var currentUser = currentUserGateway.getCurrentUser()
                .orElseThrow(() -> ApplicationException.unauthorized(
                        "Usuário não autenticado"
                ));

        if (RoleEnum.CLIENTE.equals(currentUser.role())) {
            validarTitularidade(ordemServico, emailUsuarioAutenticado);
        }

        return new StatusOrdemServicoOutput(
                ordemServico.getNumeroOs(),
                ordemServico.getStatus(),
                ordemServico.getUltimaAtualizacao());
    }

        private void validarTitularidade(OrdemServico ordemServico, String email) {
                Long clienteId = clienteGateway.findIdByUsuarioEmail(email)
                .orElseThrow(() -> ApplicationException.forbidden(
                        "Você não tem permissão para acessar esta ordem de serviço."
                ));

        if (!clienteId.equals(ordemServico.getClienteId())) {
            throw ApplicationException.forbidden(
                    "Você não tem permissão para acessar esta ordem de serviço."
            );
        }
    }
}

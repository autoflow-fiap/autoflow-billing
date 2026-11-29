package com.autoflowbilling.application.usecases.orcamento;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrcamentoGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.port.in.orcamento.ConsultarOrcamentoAutenticadoUseCase;
import com.autoflowbilling.domain.orcamento.Orcamento;
import com.autoflowbilling.domain.usuario.RoleEnum;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ConsultarOrcamentoAutenticadoUseCaseImpl implements ConsultarOrcamentoAutenticadoUseCase {
    private final OrcamentoGateway orcamentoGateway;
    private final UsuarioGateway usuarioGateway;

    @Override
    public Orcamento execute(Long id, String email) {
        Orcamento orcamento = orcamentoGateway.findById(id)
                .orElseThrow(() -> ApplicationException.notFound("Orçamento não encontrado"));
        var usuario = usuarioGateway.findByEmail(email)
                .orElseThrow(() -> ApplicationException.notFound("Usuário autenticado não encontrado"));
        if (usuario.getRole() == RoleEnum.CLIENTE
            && !email.equalsIgnoreCase(orcamento.getCliente().getEmail())) {
            throw ApplicationException.forbidden();
        }
        return orcamento;
    }
}

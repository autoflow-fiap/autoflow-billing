package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.port.in.ordemservico.AtribuirMecanicoUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.ordemservico.Diagnostico;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AtribuirMecanicoUseCaseImpl implements AtribuirMecanicoUseCase {
    private final OrdemServicoGateway ordemServicoGateway;
    private final UsuarioGateway usuarioGateway;

    @TransactionalUseCase
    @Override
    public OrdemServico execute(String numeroOs, Long mecanicoId, String mecanicoEmail) {
        OrdemServico os = ordemServicoGateway.findByNumeroOs(numeroOs)
                .orElseThrow(() -> ApplicationException.notFound("Ordem de serviço não encontrada."));
        Usuario mecanico = buscarMecanico(mecanicoId, mecanicoEmail);
        if (os.getDiagnostico() == null) os.setDiagnostico(new Diagnostico());
        os.getDiagnostico().setMecanico(mecanico);
        return ordemServicoGateway.save(os);
    }

    private Usuario buscarMecanico(Long id, String email) {
        Usuario usuario;
        if (id != null) {
            usuario = usuarioGateway.findById(id).orElseThrow(() -> ApplicationException.notFound(
                    "Mecânico não encontrado."));
        } else if (email != null && !email.isBlank()) {
            usuario = usuarioGateway.findByEmail(email).orElseThrow(() -> ApplicationException.notFound(
                    "Usuário autenticado não encontrado."));
        } else {
            throw ApplicationException.badRequest("Informe mecanicoId ou mecanicoEmail.");
        }
        if (!RoleEnum.MECANICO.equals(usuario.getRole())) {
            throw ApplicationException.badRequest("Usuário informado não é mecânico.");
        }
        return usuario;
    }
}

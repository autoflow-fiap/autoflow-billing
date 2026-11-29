package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.mapper.ServicoApplicationMapper;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.policy.OrdemServicoAccessPolicy;
import com.autoflowbilling.application.port.in.ordemservico.IncluirServicosUseCase;
import com.autoflowbilling.application.transaction.TransactionalUseCase;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;
import com.autoflowbilling.domain.ordemservico.StatusServicoOs;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;

import java.util.List;


@RequiredArgsConstructor
public class IncluirServicosUseCaseImpl implements IncluirServicosUseCase {
    private final OrdemServicoGateway ordemServicoGateway;
    private final ServicoGateway servicoGateway;
    private final UsuarioGateway usuarioGateway;
    private final OrdemServicoAccessPolicy accessPolicy;

    @TransactionalUseCase
    @Override
    public OrdemServico execute(String numeroOs, List<ServicoSolicitado> servicos,
                                      String emailUsuarioLogado) {
        OrdemServico os = ordemServicoGateway.findByNumeroOs(numeroOs)
                .orElseThrow(() -> ApplicationException.notFound("Ordem de serviço não encontrada."));
        if (StatusOrdemServico.EM_DIAGNOSTICO.equals(os.getStatus())) {
            Usuario usuario = usuarioGateway.findByEmail(emailUsuarioLogado)
                    .orElseThrow(() -> ApplicationException.notFound("Usuário autenticado não encontrado."));
            if (!RoleEnum.ADMIN.equals(usuario.getRole())) accessPolicy.validarPodeAlterarDiagnostico(os, usuario);
        }
        if (servicos == null || servicos.isEmpty()) {
            throw new IllegalArgumentException("A ordem de servico deve ter ao menos um servico solicitado.");
        }
        List<ServicoSolicitado> preenchidos = servicos.stream().map(servico -> {
            ServicoOutput catalogo = servicoGateway.findById(servico.getServicoId())
                    .map(ServicoApplicationMapper::toOutput)
                    .orElseThrow(() -> ApplicationException.notFound(
                            "Serviço não encontrado com o ID: " + servico.getServicoId()));
            ServicoSolicitado resultado = new ServicoSolicitado();
            resultado.setServicoId(catalogo.getId());
            resultado.setNome(catalogo.getNome());
            resultado.setValor(catalogo.getValor());
            resultado.setStatus(StatusServicoOs.AGUARDANDO);
            return resultado;
        }).toList();
        os.adicionarServicosSolicitados(preenchidos);
        return ordemServicoGateway.save(os);
    }
}

package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.UsuarioNaoEncontradoException;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.input.PageQuery;
import com.autoflowbilling.application.input.ordemservico.OrdemServicoFiltroInput;
import com.autoflowbilling.application.output.PageResult;
import com.autoflowbilling.application.port.in.ordemservico.ListarOrdensServicoUseCase;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ListarOrdensServicoUseCaseImpl implements ListarOrdensServicoUseCase {

    private final OrdemServicoGateway ordemServicoGateway;
    private final UsuarioGateway usuarioGateway;

    @Override
    public PageResult<OrdemServico> execute(
            OrdemServicoFiltroInput filtro,
            PageQuery pageQuery,
            String emailUsuarioLogado
    ) {
        Usuario usuario = usuarioGateway.findByEmail(emailUsuarioLogado)
                .orElseThrow(UsuarioNaoEncontradoException::new);
        String emailMecanico = RoleEnum.MECANICO.equals(usuario.getRole())
                ? emailUsuarioLogado
                : null;
        return ordemServicoGateway.findAll(filtro, emailMecanico, pageQuery);
    }
}

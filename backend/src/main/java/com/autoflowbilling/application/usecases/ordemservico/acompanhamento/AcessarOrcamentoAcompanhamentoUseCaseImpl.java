package com.autoflowbilling.application.usecases.ordemservico.acompanhamento;

import com.autoflowbilling.application.exception.AcompanhamentoPublicoNaoEncontradoException;
import com.autoflowbilling.application.exception.TokenAcompanhamentoObrigatorioException;
import com.autoflowbilling.application.gateway.AcompanhamentoPublicoGateway;
import com.autoflowbilling.application.gateway.TokenAcompanhamentoGateway;
import com.autoflowbilling.application.port.in.orcamento.ConsultarOrcamentoDaOsUseCase;
import com.autoflowbilling.application.port.in.orcamento.DecidirOrcamentoUseCase;
import com.autoflowbilling.application.port.in.ordemservico.acompanhamento.AcessarOrcamentoAcompanhamentoUseCase;
import com.autoflowbilling.domain.orcamento.Orcamento;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;


@RequiredArgsConstructor
public class AcessarOrcamentoAcompanhamentoUseCaseImpl implements AcessarOrcamentoAcompanhamentoUseCase {

    private final AcompanhamentoPublicoGateway acompanhamentoGateway;
    private final TokenAcompanhamentoGateway tokenGateway;
    private final ConsultarOrcamentoDaOsUseCase consultarOrcamentoDaOsUseCase;
    private final DecidirOrcamentoUseCase decidirOrcamentoUseCase;
    private final Clock clock;

    @Override
    public Orcamento consultar(Long orcamentoId, String token) {
        return consultarOrcamentoDaOsUseCase.execute(orcamentoId, validarEObterNumeroOs(token));
    }

    @Override
    public Orcamento aprovar(Long orcamentoId, String token) {
        return decidirOrcamentoUseCase.aprovarDaOrdem(orcamentoId, validarEObterNumeroOs(token));
    }

    private String validarEObterNumeroOs(String token) {
        if (token == null || token.isBlank()) {
            throw new TokenAcompanhamentoObrigatorioException();
        }

        var acompanhamento = acompanhamentoGateway
                .buscarPorTokenHash(tokenGateway.calcularHash(token))
                .orElseThrow(AcompanhamentoPublicoNaoEncontradoException::new);

        if (!acompanhamento.acesso().estaDisponivelEm(LocalDateTime.now(clock))) {
            throw new AcompanhamentoPublicoNaoEncontradoException();
        }

        return acompanhamento.numeroOs();
    }
}

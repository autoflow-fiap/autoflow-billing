package com.autoflowbilling.application.usecases.ordemservico.acompanhamento;

import com.autoflowbilling.application.gateway.AcompanhamentoPublicoGateway;
import com.autoflowbilling.application.gateway.TokenAcompanhamentoGateway;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.TokenAcompanhamentoOutput;
import com.autoflowbilling.application.port.in.ordemservico.acompanhamento.GerarTokenAcompanhamentoUseCase;
import com.autoflowbilling.domain.ordemservico.acompanhamento.AcessoAcompanhamento;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;


@RequiredArgsConstructor
public class GerarTokenAcompanhamentoUseCaseImpl implements GerarTokenAcompanhamentoUseCase {

    private static final long VALIDADE_TOKEN_EM_DIAS = 30;

    private final TokenAcompanhamentoGateway tokenGateway;
    private final AcompanhamentoPublicoGateway acompanhamentoGateway;
    private final Clock clock;

    @Override
    public TokenAcompanhamentoOutput execute(
            Long ordemServicoId
    ) {
        validarOrdemServicoId(ordemServicoId);

        TokenAcompanhamentoOutput tokenGerado =
                tokenGateway.gerar();

        LocalDateTime criadoEm =
                LocalDateTime.now(clock);

        AcessoAcompanhamento acesso =
                new AcessoAcompanhamento(
                        tokenGerado.hash(),
                        criadoEm,
                        criadoEm.plusDays(
                                VALIDADE_TOKEN_EM_DIAS
                        ),
                        null
                );

        acompanhamentoGateway.salvar(
                ordemServicoId,
                acesso
        );

        return tokenGerado;
    }

    private void validarOrdemServicoId(
            Long ordemServicoId
    ) {
        if (ordemServicoId == null) {
            throw new IllegalArgumentException(
                    "ID da ordem de serviço é obrigatório"
            );
        }

        if (ordemServicoId <= 0) {
            throw new IllegalArgumentException(
                    "ID da ordem de serviço deve ser positivo"
            );
        }
    }
}

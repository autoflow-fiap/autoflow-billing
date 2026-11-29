package com.autoflowbilling.application.mapper;

import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.domain.servico.Servico;

public final class ServicoApplicationMapper {
    private ServicoApplicationMapper() {
    }

    public static Servico toDomain(ServicoInput input) {
        return Servico.criar(input.nome(), input.descricao(), input.valor());
    }

    public static Servico toDomain(Long id, ServicoInput input, boolean ativo) {
        return Servico.reconstituir(id, input.nome(), input.descricao(), input.valor(), ativo);
    }

    public static ServicoOutput toOutput(Servico servico) {
        return ServicoOutput.builder()
                .id(servico.id())
                .nome(servico.nome())
                .descricao(servico.descricao())
                .valor(servico.valor())
                .ativo(servico.ativo())
                .build();
    }
}

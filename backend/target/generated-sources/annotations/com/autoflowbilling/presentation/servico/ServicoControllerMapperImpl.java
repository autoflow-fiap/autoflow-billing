package com.autoflowbilling.presentation.servico;

import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.output.servico.TempoMedioServicoMetricaOutput;
import com.autoflowbilling.presentation.servico.request.ServicoRequest;
import com.autoflowbilling.presentation.servico.response.ServicoResponse;
import com.autoflowbilling.presentation.servico.response.TempoMedioServicoResponse;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class ServicoControllerMapperImpl implements ServicoControllerMapper {

    @Override
    public ServicoInput toInput(ServicoRequest request) {
        if ( request == null ) {
            return null;
        }

        String nome = null;
        String descricao = null;
        BigDecimal valor = null;

        nome = request.nome();
        descricao = request.descricao();
        valor = request.valor();

        ServicoInput servicoInput = new ServicoInput( nome, descricao, valor );

        return servicoInput;
    }

    @Override
    public ServicoResponse toResponse(ServicoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String descricao = null;
        BigDecimal valor = null;
        boolean ativo = false;

        id = output.getId();
        nome = output.getNome();
        descricao = output.getDescricao();
        valor = output.getValor();
        ativo = output.isAtivo();

        ServicoResponse servicoResponse = new ServicoResponse( id, nome, descricao, valor, ativo );

        return servicoResponse;
    }

    @Override
    public TempoMedioServicoResponse toResponse(TempoMedioServicoMetricaOutput output) {
        if ( output == null ) {
            return null;
        }

        Long servicoId = null;
        String nomeServico = null;
        Long quantidadeExecucoes = null;
        Double tempoMedioSegundos = null;
        Double tempoMedioMinutos = null;
        Double tempoMedioHoras = null;

        servicoId = output.getServicoId();
        nomeServico = output.getNomeServico();
        quantidadeExecucoes = output.getQuantidadeExecucoes();
        tempoMedioSegundos = output.getTempoMedioSegundos();
        tempoMedioMinutos = output.getTempoMedioMinutos();
        tempoMedioHoras = output.getTempoMedioHoras();

        TempoMedioServicoResponse tempoMedioServicoResponse = new TempoMedioServicoResponse( servicoId, nomeServico, quantidadeExecucoes, tempoMedioSegundos, tempoMedioMinutos, tempoMedioHoras );

        return tempoMedioServicoResponse;
    }
}

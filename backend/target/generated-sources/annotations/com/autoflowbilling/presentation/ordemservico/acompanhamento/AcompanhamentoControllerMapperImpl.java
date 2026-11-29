package com.autoflowbilling.presentation.ordemservico.acompanhamento;

import com.autoflowbilling.application.output.ordemservico.acompanhamento.AcompanhamentoOrdemServicoOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.HistoricoStatusOsOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.ItemNecessarioOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.OrcamentoResumoOutput;
import com.autoflowbilling.application.output.ordemservico.acompanhamento.ServicoSolicitadoOutput;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.domain.ordemservico.MotivoPendenciaItem;
import com.autoflowbilling.domain.ordemservico.StatusItemNecessario;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;
import com.autoflowbilling.domain.ordemservico.StatusServicoOs;
import com.autoflowbilling.domain.pecainsumo.CategoriaPecaInsumo;
import com.autoflowbilling.presentation.ordemservico.acompanhamento.response.AcompanhamentoOrdemServicoResponse;
import com.autoflowbilling.presentation.ordemservico.acompanhamento.response.HistoricoStatusOsResponse;
import com.autoflowbilling.presentation.ordemservico.acompanhamento.response.OrcamentoResumoResponse;
import com.autoflowbilling.presentation.ordemservico.response.ItemNecessarioResponse;
import com.autoflowbilling.presentation.ordemservico.response.ServicoOsResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class AcompanhamentoControllerMapperImpl implements AcompanhamentoControllerMapper {

    @Override
    public List<AcompanhamentoOrdemServicoResponse> toResponse(List<AcompanhamentoOrdemServicoOutput> output) {
        if ( output == null ) {
            return null;
        }

        List<AcompanhamentoOrdemServicoResponse> list = new ArrayList<AcompanhamentoOrdemServicoResponse>( output.size() );
        for ( AcompanhamentoOrdemServicoOutput acompanhamentoOrdemServicoOutput : output ) {
            list.add( toResponse( acompanhamentoOrdemServicoOutput ) );
        }

        return list;
    }

    @Override
    public AcompanhamentoOrdemServicoResponse toResponse(AcompanhamentoOrdemServicoOutput output) {
        if ( output == null ) {
            return null;
        }

        String numeroOs = null;
        String placa = null;
        StatusOrdemServico statusAtual = null;
        LocalDateTime dataAbertura = null;
        LocalDateTime ultimaAtualizacao = null;
        List<ServicoOsResponse> servicosSolicitados = null;
        OrcamentoResumoResponse orcamentoAtual = null;
        StatusOrcamento situacaoAprovacao = null;
        String mensagemParaCliente = null;
        List<HistoricoStatusOsResponse> historicoStatus = null;

        numeroOs = output.numeroOs();
        placa = output.placa();
        statusAtual = output.statusAtual();
        dataAbertura = output.dataAbertura();
        ultimaAtualizacao = output.ultimaAtualizacao();
        servicosSolicitados = servicoSolicitadoOutputListToServicoOsResponseList( output.servicosSolicitados() );
        orcamentoAtual = toResponse( output.orcamentoAtual() );
        situacaoAprovacao = output.situacaoAprovacao();
        mensagemParaCliente = output.mensagemParaCliente();
        historicoStatus = historicoStatusOsOutputListToHistoricoStatusOsResponseList( output.historicoStatus() );

        AcompanhamentoOrdemServicoResponse acompanhamentoOrdemServicoResponse = new AcompanhamentoOrdemServicoResponse( numeroOs, placa, statusAtual, dataAbertura, ultimaAtualizacao, servicosSolicitados, orcamentoAtual, situacaoAprovacao, mensagemParaCliente, historicoStatus );

        return acompanhamentoOrdemServicoResponse;
    }

    @Override
    public OrcamentoResumoResponse toResponse(OrcamentoResumoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        TipoOrcamento tipo = null;
        Integer versao = null;
        StatusOrcamento status = null;
        BigDecimal totalServicos = null;
        BigDecimal totalItens = null;
        BigDecimal totalGeral = null;
        LocalDateTime criadoEm = null;
        LocalDateTime disponibilizadoEm = null;
        LocalDateTime aprovadoEm = null;
        LocalDateTime reprovadoEm = null;
        String mensagem = null;

        id = output.id();
        tipo = output.tipo();
        versao = output.versao();
        status = output.status();
        totalServicos = output.totalServicos();
        totalItens = output.totalItens();
        totalGeral = output.totalGeral();
        criadoEm = output.criadoEm();
        disponibilizadoEm = output.disponibilizadoEm();
        aprovadoEm = output.aprovadoEm();
        reprovadoEm = output.reprovadoEm();
        mensagem = output.mensagem();

        OrcamentoResumoResponse orcamentoResumoResponse = new OrcamentoResumoResponse( id, tipo, versao, status, totalServicos, totalItens, totalGeral, criadoEm, disponibilizadoEm, aprovadoEm, reprovadoEm, mensagem );

        return orcamentoResumoResponse;
    }

    @Override
    public HistoricoStatusOsResponse toResponse(HistoricoStatusOsOutput output) {
        if ( output == null ) {
            return null;
        }

        StatusOrdemServico status = null;
        String mensagemCliente = null;
        LocalDateTime registradoEm = null;

        status = output.status();
        mensagemCliente = output.mensagemCliente();
        registradoEm = output.registradoEm();

        HistoricoStatusOsResponse historicoStatusOsResponse = new HistoricoStatusOsResponse( status, mensagemCliente, registradoEm );

        return historicoStatusOsResponse;
    }

    @Override
    public ItemNecessarioResponse toResponse(ItemNecessarioOutput output) {
        if ( output == null ) {
            return null;
        }

        Long pecaInsumoId = null;
        String nome = null;
        CategoriaPecaInsumo tipo = null;
        BigDecimal valorUnitario = null;
        Integer quantidade = null;
        BigDecimal valorTotal = null;
        StatusItemNecessario status = null;
        MotivoPendenciaItem motivoPendencia = null;
        Integer quantidadeDisponivel = null;
        String mensagemStatus = null;

        pecaInsumoId = output.pecaInsumoId();
        nome = output.nome();
        tipo = output.tipo();
        valorUnitario = output.valorUnitario();
        quantidade = output.quantidade();
        valorTotal = output.valorTotal();
        status = output.status();
        motivoPendencia = output.motivoPendencia();
        quantidadeDisponivel = output.quantidadeDisponivel();
        mensagemStatus = output.mensagemStatus();

        ItemNecessarioResponse itemNecessarioResponse = new ItemNecessarioResponse( pecaInsumoId, nome, tipo, valorUnitario, quantidade, valorTotal, status, motivoPendencia, quantidadeDisponivel, mensagemStatus );

        return itemNecessarioResponse;
    }

    @Override
    public ServicoOsResponse toResponse(ServicoSolicitadoOutput output) {
        if ( output == null ) {
            return null;
        }

        Long id = null;
        Long servicoId = null;
        String nome = null;
        BigDecimal valor = null;
        StatusServicoOs status = null;
        LocalDateTime iniciadoEm = null;
        LocalDateTime finalizadoEm = null;
        List<ItemNecessarioResponse> itensNecessarios = null;

        id = output.id();
        servicoId = output.servicoId();
        nome = output.nome();
        valor = output.valor();
        status = output.status();
        iniciadoEm = output.iniciadoEm();
        finalizadoEm = output.finalizadoEm();
        itensNecessarios = itemNecessarioOutputListToItemNecessarioResponseList( output.itensNecessarios() );

        ServicoOsResponse servicoOsResponse = new ServicoOsResponse( id, servicoId, nome, valor, status, iniciadoEm, finalizadoEm, itensNecessarios );

        return servicoOsResponse;
    }

    protected List<ServicoOsResponse> servicoSolicitadoOutputListToServicoOsResponseList(List<ServicoSolicitadoOutput> list) {
        if ( list == null ) {
            return null;
        }

        List<ServicoOsResponse> list1 = new ArrayList<ServicoOsResponse>( list.size() );
        for ( ServicoSolicitadoOutput servicoSolicitadoOutput : list ) {
            list1.add( toResponse( servicoSolicitadoOutput ) );
        }

        return list1;
    }

    protected List<HistoricoStatusOsResponse> historicoStatusOsOutputListToHistoricoStatusOsResponseList(List<HistoricoStatusOsOutput> list) {
        if ( list == null ) {
            return null;
        }

        List<HistoricoStatusOsResponse> list1 = new ArrayList<HistoricoStatusOsResponse>( list.size() );
        for ( HistoricoStatusOsOutput historicoStatusOsOutput : list ) {
            list1.add( toResponse( historicoStatusOsOutput ) );
        }

        return list1;
    }

    protected List<ItemNecessarioResponse> itemNecessarioOutputListToItemNecessarioResponseList(List<ItemNecessarioOutput> list) {
        if ( list == null ) {
            return null;
        }

        List<ItemNecessarioResponse> list1 = new ArrayList<ItemNecessarioResponse>( list.size() );
        for ( ItemNecessarioOutput itemNecessarioOutput : list ) {
            list1.add( toResponse( itemNecessarioOutput ) );
        }

        return list1;
    }
}

package com.autoflowbilling.presentation.ordemservico.reparoadicional;

import com.autoflowbilling.application.input.ordemservico.reparoadicional.CriarReparoAdicionalCommand;
import com.autoflowbilling.application.input.ordemservico.reparoadicional.ItemReparoAdicionalCommand;
import com.autoflowbilling.application.input.ordemservico.reparoadicional.ServicoReparoAdicionalCommand;
import com.autoflowbilling.application.output.ordemservico.reparoadicional.CriarReparoAdicionalOutput;
import com.autoflowbilling.presentation.ordemservico.reparoadicional.request.CriarReparoAdicionalRequest;
import com.autoflowbilling.presentation.ordemservico.reparoadicional.request.ServicoReparoAdicionalRequest;
import com.autoflowbilling.presentation.ordemservico.reparoadicional.response.CriarReparoAdicionalResponse;
import com.autoflowbilling.presentation.ordemservico.request.ItensNecessariosRequest;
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
public class ReparoAdicionalRestMapperImpl implements ReparoAdicionalRestMapper {

    @Override
    public CriarReparoAdicionalCommand toCommand(String numeroOs, String emailMecanico, CriarReparoAdicionalRequest request) {
        if ( numeroOs == null && emailMecanico == null && request == null ) {
            return null;
        }

        List<ServicoReparoAdicionalCommand> servicos = null;
        if ( request != null ) {
            servicos = servicoReparoAdicionalRequestListToServicoReparoAdicionalCommandList( request.servicos() );
        }
        String numeroOs1 = null;
        numeroOs1 = numeroOs;
        String emailMecanico1 = null;
        emailMecanico1 = emailMecanico;

        CriarReparoAdicionalCommand criarReparoAdicionalCommand = new CriarReparoAdicionalCommand( numeroOs1, emailMecanico1, servicos );

        return criarReparoAdicionalCommand;
    }

    @Override
    public CriarReparoAdicionalResponse toResponse(CriarReparoAdicionalOutput output) {
        if ( output == null ) {
            return null;
        }

        Long reparoAdicionalId = null;
        Long orcamentoId = null;
        String publicUrl = null;

        reparoAdicionalId = output.reparoAdicionalId();
        orcamentoId = output.orcamentoId();
        publicUrl = output.publicUrl();

        CriarReparoAdicionalResponse criarReparoAdicionalResponse = new CriarReparoAdicionalResponse( reparoAdicionalId, orcamentoId, publicUrl );

        return criarReparoAdicionalResponse;
    }

    @Override
    public ServicoReparoAdicionalCommand toCommand(ServicoReparoAdicionalRequest request) {
        if ( request == null ) {
            return null;
        }

        Long servicoId = null;
        List<ItemReparoAdicionalCommand> itensNecessarios = null;

        servicoId = request.servicoId();
        itensNecessarios = itensNecessariosRequestListToItemReparoAdicionalCommandList( request.itensNecessarios() );

        ServicoReparoAdicionalCommand servicoReparoAdicionalCommand = new ServicoReparoAdicionalCommand( servicoId, itensNecessarios );

        return servicoReparoAdicionalCommand;
    }

    @Override
    public ItemReparoAdicionalCommand toCommand(ItensNecessariosRequest request) {
        if ( request == null ) {
            return null;
        }

        Long pecaInsumoId = null;
        Integer quantidade = null;

        pecaInsumoId = request.pecaInsumoId();
        quantidade = request.quantidade();

        ItemReparoAdicionalCommand itemReparoAdicionalCommand = new ItemReparoAdicionalCommand( pecaInsumoId, quantidade );

        return itemReparoAdicionalCommand;
    }

    protected List<ServicoReparoAdicionalCommand> servicoReparoAdicionalRequestListToServicoReparoAdicionalCommandList(List<ServicoReparoAdicionalRequest> list) {
        if ( list == null ) {
            return null;
        }

        List<ServicoReparoAdicionalCommand> list1 = new ArrayList<ServicoReparoAdicionalCommand>( list.size() );
        for ( ServicoReparoAdicionalRequest servicoReparoAdicionalRequest : list ) {
            list1.add( toCommand( servicoReparoAdicionalRequest ) );
        }

        return list1;
    }

    protected List<ItemReparoAdicionalCommand> itensNecessariosRequestListToItemReparoAdicionalCommandList(List<ItensNecessariosRequest> list) {
        if ( list == null ) {
            return null;
        }

        List<ItemReparoAdicionalCommand> list1 = new ArrayList<ItemReparoAdicionalCommand>( list.size() );
        for ( ItensNecessariosRequest itensNecessariosRequest : list ) {
            list1.add( toCommand( itensNecessariosRequest ) );
        }

        return list1;
    }
}

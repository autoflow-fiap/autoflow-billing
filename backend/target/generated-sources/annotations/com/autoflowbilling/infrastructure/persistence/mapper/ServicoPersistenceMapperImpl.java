package com.autoflowbilling.infrastructure.persistence.mapper;

import com.autoflowbilling.domain.servico.Servico;
import com.autoflowbilling.infrastructure.persistence.entity.servico.ServicoEntity;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-11-29T19:58:10-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.11 (Oracle Corporation)"
)
@Component
public class ServicoPersistenceMapperImpl implements ServicoPersistenceMapper {

    @Override
    public ServicoEntity mapToEntity(Servico servico) {
        if ( servico == null ) {
            return null;
        }

        ServicoEntity servicoEntity = new ServicoEntity();

        servicoEntity.setNome( servico.nome() );
        servicoEntity.setValor( servico.valor() );
        servicoEntity.setDescricao( servico.descricao() );

        return servicoEntity;
    }

    @Override
    public void updateEntity(Servico servico, ServicoEntity entity) {
        if ( servico == null ) {
            return;
        }

        entity.setNome( servico.nome() );
        entity.setValor( servico.valor() );
        entity.setDescricao( servico.descricao() );
    }

    @Override
    public Servico mapToDomain(ServicoEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String nome = null;
        String descricao = null;
        BigDecimal valor = null;
        boolean ativo = false;

        id = entity.getId();
        nome = entity.getNome();
        descricao = entity.getDescricao();
        valor = entity.getValor();
        ativo = entity.isAtivo();

        Servico servico = new Servico( id, nome, descricao, valor, ativo );

        return servico;
    }
}

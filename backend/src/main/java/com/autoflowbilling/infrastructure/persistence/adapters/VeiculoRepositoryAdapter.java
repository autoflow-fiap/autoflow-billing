package com.autoflowbilling.infrastructure.persistence.adapters;

import com.autoflowbilling.application.gateway.VeiculoGateway;
import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.PageInput;
import com.autoflowbilling.application.input.veiculo.VeiculoFiltro;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.PageOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;
import com.autoflowbilling.infrastructure.persistence.entity.cliente.ClienteEntity;
import com.autoflowbilling.infrastructure.persistence.entity.veiculo.VeiculoEntity;
import com.autoflowbilling.infrastructure.persistence.mapper.VeiculoMapper;
import com.autoflowbilling.infrastructure.persistence.repository.ClienteRepository;
import com.autoflowbilling.infrastructure.persistence.repository.VeiculoRepository;
import com.autoflowbilling.infrastructure.persistence.repository.VeiculoSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VeiculoRepositoryAdapter implements VeiculoGateway {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoMapper veiculoMapper;

    @Override
    public VeiculoOutput save(CadastrarVeiculoCommand input, Long clienteId) {
        ClienteEntity cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalStateException("Cliente não encontrado durante o cadastro do veículo"));

        VeiculoEntity veiculo = veiculoMapper.mapToEntity(input, cliente);
        return veiculoMapper.mapToOutput(veiculoRepository.save(veiculo));
    }

    @Override
    public VeiculoOutput update(Long id, VeiculoInput input) {
        VeiculoEntity veiculo = veiculoRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Veículo não encontrado durante a atualização"));

        veiculoMapper.updateEntity(input, veiculo);
        return veiculoMapper.mapToOutput(veiculoRepository.save(veiculo));
    }

    @Override
    public Optional<VeiculoOutput> findById(Long id) {
        return veiculoRepository.findById(id).map(veiculoMapper::mapToOutput);
    }

    @Override
    public Optional<VeiculoOutput> findByPlaca(String placa) {
        return veiculoRepository.findByPlaca(placa).map(veiculoMapper::mapToOutput);
    }

    @Override
    public boolean existsByPlaca(String placa) {
        return veiculoRepository.existsByPlaca(placa);
    }

    @Override
    public PageOutput<VeiculoOutput> findAll(VeiculoFiltro filtro, PageInput page) {
        PageRequest pageable = PageRequest.of(page.page(), page.size(), Sort.by("id").descending());
        Page<VeiculoOutput> result = veiculoRepository
                .findAll(VeiculoSpecifications.comFiltros(filtro), pageable)
                .map(veiculoMapper::mapToOutput);

        return new PageOutput<>(result.getContent(), result.getNumber(), result.getSize(), result.getTotalElements());
    }

    @Override
    public boolean existsById(Long id) {
        return veiculoRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        veiculoRepository.deleteById(id);
    }
}

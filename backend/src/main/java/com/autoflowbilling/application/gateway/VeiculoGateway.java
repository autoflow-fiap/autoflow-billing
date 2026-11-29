package com.autoflowbilling.application.gateway;

import com.autoflowbilling.application.input.veiculo.CadastrarVeiculoCommand;
import com.autoflowbilling.application.input.veiculo.PageInput;
import com.autoflowbilling.application.input.veiculo.VeiculoFiltro;
import com.autoflowbilling.application.input.veiculo.VeiculoInput;
import com.autoflowbilling.application.output.veiculo.PageOutput;
import com.autoflowbilling.application.output.veiculo.VeiculoOutput;

import java.util.Optional;

public interface VeiculoGateway {

    VeiculoOutput save(CadastrarVeiculoCommand input, Long clienteId);

    VeiculoOutput update(Long id, VeiculoInput input);

    Optional<VeiculoOutput> findById(Long id);

    Optional<VeiculoOutput> findByPlaca(String placa);

    boolean existsByPlaca(String placa);

    PageOutput<VeiculoOutput> findAll(VeiculoFiltro filtro, PageInput page);

    boolean existsById(Long id);

    void deleteById(Long id);
}

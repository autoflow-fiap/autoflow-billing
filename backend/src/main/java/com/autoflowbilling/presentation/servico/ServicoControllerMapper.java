package com.autoflowbilling.presentation.servico;

import com.autoflowbilling.application.input.servico.ServicoInput;
import com.autoflowbilling.application.output.servico.ServicoOutput;
import com.autoflowbilling.application.output.servico.TempoMedioServicoMetricaOutput;
import com.autoflowbilling.presentation.servico.request.ServicoRequest;
import com.autoflowbilling.presentation.servico.response.ServicoResponse;
import com.autoflowbilling.presentation.servico.response.TempoMedioServicoResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ServicoControllerMapper {

    ServicoInput toInput(ServicoRequest request);

    ServicoResponse toResponse(ServicoOutput output);

    TempoMedioServicoResponse toResponse(TempoMedioServicoMetricaOutput output);
}

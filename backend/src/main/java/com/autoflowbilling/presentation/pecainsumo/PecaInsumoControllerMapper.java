package com.autoflowbilling.presentation.pecainsumo;

import com.autoflowbilling.application.input.pecainsumo.PecaInsumoInput;
import com.autoflowbilling.application.output.pecainsumo.PecaInsumoOutput;
import com.autoflowbilling.presentation.pecainsumo.request.PecaInsumoRequest;
import com.autoflowbilling.presentation.pecainsumo.response.PecaInsumoResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PecaInsumoControllerMapper {
    PecaInsumoInput toInput(PecaInsumoRequest request);

    PecaInsumoResponse toResponse(PecaInsumoOutput output);
}

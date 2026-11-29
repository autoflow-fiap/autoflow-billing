package com.autoflowbilling.presentation.handler;

import com.autoflowbilling.infrastructure.persistence.entity.SagaInstanceEntity;
import com.autoflowbilling.infrastructure.persistence.repository.SagaInstanceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/sagas")
public class SagaController {
    private final SagaInstanceRepository repository;

    public SagaController(SagaInstanceRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{sagaId}")
    public ResponseEntity<SagaInstanceEntity> get(@PathVariable UUID sagaId) {
        return repository.findById(sagaId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

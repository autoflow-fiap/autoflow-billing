package com.autoflowbilling.presentation.orcamento;

import com.autoflowbilling.application.service.OrcamentoService;
import com.autoflowbilling.presentation.orcamento.request.AprovarOrcamentoRequest;
import com.autoflowbilling.presentation.orcamento.request.RecusarOrcamentoRequest;
import com.autoflowbilling.presentation.orcamento.response.OrcamentoResponse;
import com.autoflowbilling.application.gateway.OrcamentoDocumentoGateway;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public/orcamentos")
public class PublicOrcamentoController {
    private final OrcamentoService service;
    private final OrcamentoDocumentoGateway documentoGateway;

    public PublicOrcamentoController(OrcamentoService service, OrcamentoDocumentoGateway documentoGateway) {
        this.service = service;
        this.documentoGateway = documentoGateway;
    }

    @GetMapping("/{id}")
    public OrcamentoResponse consultar(@PathVariable Long id, @RequestParam String token) {
        return OrcamentoResponse.from(service.buscarPorToken(id, token));
    }

    @PostMapping("/{id}/aprovar")
    public OrcamentoResponse aprovar(@PathVariable Long id,
                                     @RequestParam String token,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String key,
                                     @RequestBody(required = false) AprovarOrcamentoRequest request) {
        var orcamento = service.buscarPorToken(id, token);
        String nome = request == null ? null : request.nome();
        return OrcamentoResponse.from(service.aprovar(orcamento.getId(), nome, key));
    }

    @PostMapping("/{id}/recusar")
    public OrcamentoResponse recusar(@PathVariable Long id,
                                     @RequestParam String token,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String key,
                                     @RequestBody(required = false) RecusarOrcamentoRequest request) {
        var orcamento = service.buscarPorToken(id, token);
        String motivo = request == null ? null : request.motivo();
        String nome = request == null ? null : request.nome();
        return OrcamentoResponse.from(service.recusar(orcamento.getId(), motivo, nome, key));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable Long id, @RequestParam String token) {
        var orcamento = service.buscarPorToken(id, token);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"orcamento-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(documentoGateway.gerarPdf(orcamento));
    }
}

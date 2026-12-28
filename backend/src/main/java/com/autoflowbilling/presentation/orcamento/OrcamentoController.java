package com.autoflowbilling.presentation.orcamento;

import com.autoflowbilling.application.input.orcamento.OrcamentoFiltro;
import com.autoflowbilling.application.gateway.OrcamentoDocumentoGateway;
import com.autoflowbilling.application.service.OrcamentoService;
import com.autoflowbilling.domain.orcamento.StatusOrcamento;
import com.autoflowbilling.domain.orcamento.TipoOrcamento;
import com.autoflowbilling.presentation.orcamento.request.AprovarOrcamentoRequest;
import com.autoflowbilling.presentation.orcamento.request.RecusarOrcamentoRequest;
import com.autoflowbilling.presentation.orcamento.response.OrcamentoResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orcamentos")
public class OrcamentoController {
    private final OrcamentoService service;
    private final OrcamentoDocumentoGateway documentoGateway;

    public OrcamentoController(OrcamentoService service, OrcamentoDocumentoGateway documentoGateway) {
        this.service = service;
        this.documentoGateway = documentoGateway;
    }

    @GetMapping
    public List<OrcamentoResponse> listar(
            @RequestParam(required = false) StatusOrcamento status,
            @RequestParam(required = false) String numeroOs,
            @RequestParam(required = false) String placa,
            @RequestParam(required = false) String clienteEmail,
            @RequestParam(required = false) String clienteDocumento,
            @RequestParam(required = false) TipoOrcamento tipo) {
        return service.listar(new OrcamentoFiltro(status, numeroOs, placa, clienteEmail, clienteDocumento, tipo))
                .stream().map(OrcamentoResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OrcamentoResponse buscar(@PathVariable Long id) {
        return OrcamentoResponse.from(service.buscar(id));
    }

    @PostMapping("/{id}/aprovar")
    public OrcamentoResponse aprovar(@PathVariable Long id,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String key,
                                     @RequestBody(required = false) AprovarOrcamentoRequest request) {
        String nome = request == null ? null : request.nome();
        return OrcamentoResponse.from(service.aprovar(id, nome, key));
    }

    @PostMapping("/{id}/recusar")
    public OrcamentoResponse recusar(@PathVariable Long id,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String key,
                                     @RequestBody(required = false) RecusarOrcamentoRequest request) {
        String motivo = request == null ? null : request.motivo();
        String nome = request == null ? null : request.nome();
        return OrcamentoResponse.from(service.recusar(id, motivo, nome, key));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        var orcamento = service.buscar(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"orcamento-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(documentoGateway.gerarPdf(orcamento));
    }
}

package com.autoflowbilling.domain.orcamento;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrcamentoReferenciaIntegracaoTest {
    @Test
    void acceptsCompleteNewSnapshotAndLegacySnapshotWithoutOrigin() {
        UUID osId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID filialId = UUID.randomUUID();
        UUID diagnosisId = UUID.randomUUID();

        var complete = new OrcamentoReferenciaIntegracao(osId, filialId, quoteId,
                "DIAGNOSIS", diagnosisId, 3);
        var legacy = new OrcamentoReferenciaIntegracao(osId, null, quoteId, null, null, 0);

        assertEquals(diagnosisId, complete.origemId());
        assertEquals(3, complete.revisaoOrigem());
        assertNull(legacy.filialId());
        assertNull(legacy.tipoOrigem());
    }

    @Test
    void rejectsPartialOrInvalidOriginSnapshot() {
        UUID osId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () ->
                        new OrcamentoReferenciaIntegracao(osId, null, quoteId, "DIAGNOSIS", null, 0)),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        new OrcamentoReferenciaIntegracao(osId, null, quoteId, null, UUID.randomUUID(), 1)),
                () -> assertThrows(IllegalArgumentException.class, () ->
                        new OrcamentoReferenciaIntegracao(osId, null, quoteId, "DIAGNOSIS", UUID.randomUUID(), 0)));
    }

    @Test
    void valueEqualityTracksTheCompleteIntegrationReference() {
        UUID osId = UUID.randomUUID();
        UUID filialId = UUID.randomUUID();
        UUID quoteId = UUID.randomUUID();
        UUID diagnosisId = UUID.randomUUID();
        var first = new OrcamentoReferenciaIntegracao(osId, filialId, quoteId, "DIAGNOSIS", diagnosisId, 2);
        var same = new OrcamentoReferenciaIntegracao(osId, filialId, quoteId, "DIAGNOSIS", diagnosisId, 2);
        var anotherRevision = new OrcamentoReferenciaIntegracao(osId, filialId, quoteId,
                "DIAGNOSIS", diagnosisId, 3);

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
        assertNotEquals(first, anotherRevision);
        assertNotEquals(first, null);
        assertNotEquals(first, "not a reference");
        assertTrue(first.toString().contains("DIAGNOSIS"));
    }
}

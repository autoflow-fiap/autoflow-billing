package com.autoflowbilling.application.policy;

import com.autoflowbilling.application.gateway.ClienteGateway;
import com.autoflowbilling.application.output.cliente.ClienteOutput;
import com.autoflowbilling.domain.cliente.ClienteStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteAtivoPolicyTest {

    @Mock
    private ClienteGateway clienteGateway;

    @Test
    void deveManterPerfisNaoClienteInalterados() {
        var policy = new ClienteAtivoPolicy(clienteGateway);

        assertTrue(policy.podeAutenticar("52998224725", false));
        verifyNoInteractions(clienteGateway);
    }

    @Test
    void devePermitirClienteAtivo() {
        var policy = new ClienteAtivoPolicy(clienteGateway);
        when(clienteGateway.findByUsuarioCpfCnpj("11144477735"))
                .thenReturn(Optional.of(ClienteOutput.builder().status(ClienteStatus.ATIVO).build()));

        assertTrue(policy.podeAutenticar("11144477735", true));
    }

    @Test
    void deveBloquearClienteInativo() {
        var policy = new ClienteAtivoPolicy(clienteGateway);
        when(clienteGateway.findByUsuarioCpfCnpj("11144477735"))
                .thenReturn(Optional.of(ClienteOutput.builder().status(ClienteStatus.INATIVO).build()));

        assertFalse(policy.podeAutenticar("11144477735", true));
    }

    @Test
    void devePermitirUsuarioClienteSemVinculo() {
        var policy = new ClienteAtivoPolicy(clienteGateway);
        when(clienteGateway.findByUsuarioCpfCnpj("98765432100"))
                .thenReturn(Optional.empty());

        assertTrue(policy.podeAutenticar("98765432100", true));
    }
}

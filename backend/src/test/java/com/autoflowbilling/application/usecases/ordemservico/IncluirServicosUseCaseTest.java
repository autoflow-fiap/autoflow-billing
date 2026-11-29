package com.autoflowbilling.application.usecases.ordemservico;

import com.autoflowbilling.application.exception.ApplicationException;
import com.autoflowbilling.application.gateway.OrdemServicoGateway;
import com.autoflowbilling.application.gateway.ServicoGateway;
import com.autoflowbilling.application.gateway.UsuarioGateway;
import com.autoflowbilling.application.policy.OrdemServicoAccessPolicy;
import com.autoflowbilling.domain.ordemservico.Diagnostico;
import com.autoflowbilling.domain.ordemservico.OrdemServico;
import com.autoflowbilling.domain.ordemservico.ServicoSolicitado;
import com.autoflowbilling.domain.ordemservico.StatusOrdemServico;
import com.autoflowbilling.domain.servico.Servico;
import com.autoflowbilling.domain.usuario.RoleEnum;
import com.autoflowbilling.domain.usuario.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncluirServicosUseCaseTest {

    @Mock
    private OrdemServicoGateway ordemServicoGateway;
    @Mock
    private ServicoGateway servicoGateway;
    @Mock
    private UsuarioGateway usuarioGateway;
    @Mock
    private OrdemServicoAccessPolicy accessPolicy;

    private static Usuario usuario(RoleEnum role, Long id) {
        var usuario = new Usuario();
        usuario.setId(id);
        usuario.setRole(role);
        usuario.setEmail(role == RoleEnum.ADMIN ? "admin@autoflow.com" : "mecanico@autoflow.com");
        usuario.setCpfCnpj(id == 1L ? "52998224725" : id == 2L ? "12345678909" : "11144477735");
        return usuario;
    }

    private static void assertType(ApplicationException.ErrorType type,
                                   org.junit.jupiter.api.function.Executable executable) {
        assertEquals(type, assertThrows(ApplicationException.class, executable).type());
    }

    private static OrdemServico ordem(StatusOrdemServico status) {
        var ordem = new OrdemServico();
        ordem.setStatus(status);
        return ordem;
    }

    private static Servico servico(Long id) {
        return Servico.reconstituir(id, "Troca de oleo", "Descricao", new BigDecimal("100.00"), true);
    }

    @Test
    void deveIncluirServicoParaAdminDuranteDiagnostico() {
        OrdemServico ordem = ordem(StatusOrdemServico.EM_DIAGNOSTICO);
        Servico catalogo = servico(5L);
        Usuario admin = usuario(RoleEnum.ADMIN, 1L);
        when(ordemServicoGateway.findByNumeroOs("OS-1")).thenReturn(Optional.of(ordem));
        when(usuarioGateway.findByEmail("admin@autoflow.com"))
                .thenReturn(Optional.of(admin));
        when(servicoGateway.findById(5L)).thenReturn(Optional.of(catalogo));
        when(ordemServicoGateway.save(ordem)).thenReturn(ordem);

        var resultado = new IncluirServicosUseCaseImpl(ordemServicoGateway, servicoGateway,
                usuarioGateway, accessPolicy).execute("OS-1",
                List.of(new ServicoSolicitado(5L)), "admin@autoflow.com");

        assertEquals(1, resultado.getServicosSolicitados().size());
        assertEquals("Troca de oleo", resultado.getServicosSolicitados().get(0).getNome());
        verify(accessPolicy, never()).validarPodeAlterarDiagnostico(ordem, admin);
    }

    private OrdemServico incluir(String numeroOs, List<ServicoSolicitado> servicos,
                                       String email) {
        return new IncluirServicosUseCaseImpl(ordemServicoGateway, servicoGateway,
                usuarioGateway, accessPolicy).execute(numeroOs, servicos, email);
    }

    @Test
    void deveValidarMecanicoEIncluirServicoForaDoDiagnostico() {
        OrdemServico ordem = ordem(StatusOrdemServico.EM_DIAGNOSTICO);
        ordem.setDiagnostico(new Diagnostico());
        Usuario mecanico = usuario(RoleEnum.MECANICO, 2L);
        Servico catalogo = servico(6L);
        when(ordemServicoGateway.findByNumeroOs("OS-2")).thenReturn(Optional.of(ordem));
        when(usuarioGateway.findByEmail("mecanico@autoflow.com"))
                .thenReturn(Optional.of(mecanico));
        when(servicoGateway.findById(6L)).thenReturn(Optional.of(catalogo));
        when(servicoGateway.findById(7L)).thenReturn(Optional.of(servico(7L)));
        when(ordemServicoGateway.save(ordem)).thenReturn(ordem);

        new IncluirServicosUseCaseImpl(ordemServicoGateway, servicoGateway,
                usuarioGateway, accessPolicy).execute("OS-2",
                List.of(new ServicoSolicitado(6L)), "mecanico@autoflow.com");

        verify(accessPolicy).validarPodeAlterarDiagnostico(ordem, mecanico);

        ordem.setStatus(StatusOrdemServico.RECEBIDA);
        new IncluirServicosUseCaseImpl(ordemServicoGateway, servicoGateway,
                usuarioGateway, accessPolicy).execute("OS-2",
                List.of(new ServicoSolicitado(7L)), "nao-consulta@email.com");
        verify(usuarioGateway, never()).findByEmail("nao-consulta@email.com");
    }

    @Test
    void deveRejeitarEntradasEReferenciasInexistentes() {
        when(ordemServicoGateway.findByNumeroOs("ausente")).thenReturn(Optional.empty());
        assertType(ApplicationException.ErrorType.NOT_FOUND, () -> incluir("ausente", List.of(), "admin"));

        OrdemServico ordem = ordem(StatusOrdemServico.RECEBIDA);
        when(ordemServicoGateway.findByNumeroOs("OS-3")).thenReturn(Optional.of(ordem));
        assertThrows(IllegalArgumentException.class,
                () -> incluir("OS-3", null, "admin"));
        assertThrows(IllegalArgumentException.class,
                () -> incluir("OS-3", List.of(), "admin"));

        ordem.setStatus(StatusOrdemServico.EM_DIAGNOSTICO);
        when(usuarioGateway.findByEmail("ausente"))
                .thenReturn(Optional.empty());
        assertType(ApplicationException.ErrorType.NOT_FOUND,
                () -> incluir("OS-3", List.of(new ServicoSolicitado(5L)), "ausente"));

        when(usuarioGateway.findByEmail("atendente"))
                .thenReturn(Optional.of(usuario(RoleEnum.ATENDENTE, 3L)));
        when(servicoGateway.findById(5L)).thenReturn(Optional.empty());
        assertType(ApplicationException.ErrorType.NOT_FOUND,
                () -> incluir("OS-3", List.of(new ServicoSolicitado(5L)), "atendente"));
    }
}

package br.com.oficina48.infrastructure.repository;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    private Usuario usuarioDono;

    private final String DOCUMENTO = "16688237806";
    private final String DOCUMENTO_2 = "22351242408";


    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setNome("Admin Sistema");
        usuario.setEmail("admin@oficina.com");
        usuarioDono = usuarioRepository.salvar(usuario);
    }

    @Test
    @DisplayName("Deve salvar cliente com sucesso no schema dados_cliente")
    void deveSalvarCliente() {
        Usuario usuario = new Usuario();
        usuario.setNome("Admin");
        usuario.setEmail("admin@oficina.com");
        usuario = usuarioRepository.salvar(usuario);

        Cliente cliente = new Cliente("Nome Teste", DOCUMENTO, "11999999999");
        cliente.setUsuario(usuario);

        Cliente salvo = clienteRepository.salvar(cliente);

        assertNotNull(salvo.getId());
        assertEquals("Nome Teste", salvo.getNome());
    }

    @Test
    @DisplayName("Deve buscar um cliente por ID com sucesso")
    void deveBuscarPorId() {
        Cliente cliente = new Cliente("Carlos", DOCUMENTO, "11999999999");
        cliente.setUsuario(usuarioDono);
        Cliente salvo = clienteRepository.salvar(cliente);

        Optional<Cliente> encontrado = clienteRepository.buscarPorId(salvo.getId());

        assertTrue(encontrado.isPresent());
        assertEquals("Carlos", encontrado.get().getNome());
    }

    @Test
    @DisplayName("Deve buscar um cliente por documento com sucesso")
    void deveBuscarPorDocumento() {
        Cliente cliente = new Cliente("Empresa X", DOCUMENTO, "11999999999");
        cliente.setUsuario(usuarioDono);
        clienteRepository.salvar(cliente);

        Optional<Cliente> encontrado = clienteRepository.buscarPorDocumento(DOCUMENTO);

        assertTrue(encontrado.isPresent());
        assertEquals(DOCUMENTO, encontrado.get().getDocumento());
    }

    @Test
    @DisplayName("Deve listar todos os clientes que não foram deletados")
    void deveListarTodos() {
        Cliente cliente1 = new Cliente("Cliente Ativo 1", DOCUMENTO, "11999999999");
        cliente1.setUsuario(usuarioDono);

        Cliente cliente2 = new Cliente("Cliente Ativo 2", DOCUMENTO_2, "12999999999");
        cliente2.setUsuario(usuarioDono);

        clienteRepository.salvar(cliente1);
        clienteRepository.salvar(cliente2);

        List<Cliente> clientes = clienteRepository.listarTodos();

        assertEquals(2, clientes.size());
        assertTrue(clientes.stream().anyMatch(c -> c.getNome().equals("Cliente Ativo 1")));
    }

    @Test
    @DisplayName("Deve realizar a exclusão lógica (soft delete) com sucesso")
    void deveDeletarCliente() {
        Cliente cliente = new Cliente("Para Deletar", DOCUMENTO_2, "000");
        cliente.setUsuario(usuarioDono);
        Cliente salvo = clienteRepository.salvar(cliente);

        clienteRepository.deletar(salvo.getId());

        entityManager.flush();
        entityManager.clear();

        Optional<Cliente> removido = clienteRepository.buscarPorId(salvo.getId());
        assertTrue(removido.isEmpty(), "O cliente não deve ser encontrado após o soft delete");

        Object deletedAt = entityManager.createNativeQuery(
                "SELECT deleted_at FROM dados_cliente.cliente WHERE id = " + salvo.getId()
        ).getSingleResult();
        assertNotNull(deletedAt, "O campo deleted_at no banco deve estar preenchido");
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar deletar um ID que não existe")
    void deveLancarExcecaoAoDeletarInexistente() {
        assertThrows(RuntimeException.class, () -> {
            clienteRepository.deletar(9999L);
        });
    }
}

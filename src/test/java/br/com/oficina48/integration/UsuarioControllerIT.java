package br.com.oficina48.integration;

import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.PerfilRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UsuarioControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SqsProducer sqsProducer;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .build().findAndRegisterModules();

    private Perfil perfilAdmin;
    private Perfil perfilCliente;

    @BeforeEach
    void setUp() {
        // Limpar dados de teste anteriores
        usuarioRepository.listarTodos().forEach(u -> usuarioRepository.deletar(u.getId()));
        perfilRepository.listarTodos().forEach(p -> perfilRepository.deletar(p.getId()));

        // Criar perfis padrão para os testes
        perfilAdmin = new Perfil("ADMIN");
        perfilAdmin = perfilRepository.salvar(perfilAdmin);

        perfilCliente = new Perfil("CLIENTE");
        perfilCliente = perfilRepository.salvar(perfilCliente);
    }

    @Test
    @Transactional
    @DisplayName("Deve criar um novo usuário com sucesso")
    void deveCriarUsuario() throws Exception {
        String usuarioRequest = """
            {
                "nome": "João da Silva",
                "email": "joao@email.com",
                "senha": "Senha@123",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated())
                .andExpect(MockMvcResultMatchers.header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("João da Silva"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));

        final var usuarios = usuarioRepository.listarTodos();
        assertEquals(1, usuarios.size(), "Deveria haver exatamente um usuário no repositório");
    }

    @Test
    @Transactional
    @DisplayName("Deve listar todos os usuários")
    void deveListarUsuarios() throws Exception {
        Usuario usuario1 = new Usuario("João da Silva", "joao@email.com", "senha123");
        usuario1 = usuarioRepository.salvar(usuario1);

        Usuario usuario2 = new Usuario("Maria Souza", "maria@email.com", "senha456");
        usuario2 = usuarioRepository.salvar(usuario2);

        mockMvc.perform(get("/usuarios")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @Transactional
    @DisplayName("Deve atualizar um usuário existente")
    void deveAtualizarUsuario() throws Exception {
        Usuario usuario = new Usuario("João da Silva", "joao@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        String usuarioUpdateRequest = """
            {
                "nome": "João da Silva Atualizado",
                "email": "joao.novo@email.com",
                "senha": "NovaSenha@456",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(put("/usuarios/{id}", usuario.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuario.getId()))
                .andExpect(jsonPath("$.nome").value("João da Silva Atualizado"))
                .andExpect(jsonPath("$.email").value("joao.novo@email.com"));
    }

    @Test
    @Transactional
    @DisplayName("Deve deletar um usuário existente")
    void deveDeletarUsuario() throws Exception {
        Usuario usuario = new Usuario("João da Silva", "joao@email.com", "senha123");
        usuario = usuarioRepository.salvar(usuario);

        mockMvc.perform(delete("/usuarios/{id}", usuario.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNoContent());

        final var usuarios = usuarioRepository.listarTodos();
        assertEquals(0, usuarios.size(), "Não deveria haver usuários no repositório após deleção");
    }

    @Test
    @Transactional
    @DisplayName("Deve criar usuário mesmo com email em formato estranho (sem validação de email)")
    void deveCriarUsuarioComEmailEmFormatoEstranho() throws Exception {
        String usuarioRequest = """
            {
                "nome": "João da Silva",
                "email": "email_sem_arroba",
                "senha": "Senha@123",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar usuário com senha fraca (sem validação de força)")
    void deveCriarUsuarioComSenhaFraca() throws Exception {
        String usuarioRequest = """
            {
                "nome": "João da Silva",
                "email": "joao@email.com",
                "senha": "123",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @Transactional
    @DisplayName("Deve criar usuário com email duplicado (sem validação de duplicidade)")
    void deveCriarUsuarioComEmailDuplicado() throws Exception {
        Usuario usuarioExistente = new Usuario("João da Silva", "joao@email.com", "senha123");
        usuarioRepository.salvar(usuarioExistente);

        String usuarioRequest = """
            {
                "nome": "Outro João",
                "email": "joao@email.com",
                "senha": "Senha@456",
                "perfis": [%d]
            }
            """.formatted(perfilCliente.getId());

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem autenticação")
    void deveRetornar403SemAutenticacao() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve retornar 403 ao tentar acessar sem permissão de admin")
    void deveRetornar403SemPermissaoAdmin() throws Exception {
        mockMvc.perform(get("/usuarios")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar erro 404 ao atualizar usuário inexistente")
    void deveRetornar404AoAtualizarUsuarioInexistente() throws Exception {
        String usuarioUpdateRequest = """
            {
                "nome": "João Inexistente",
                "email": "inexistente@email.com",
                "senha": "NovaSenha@456",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(put("/usuarios/{id}", 9999)
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar erro 404 ao deletar usuário inexistente")
    void deveRetornar404AoDeletarUsuarioInexistente() throws Exception {
        mockMvc.perform(delete("/usuarios/{id}", 9999)
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve retornar erro ao criar usuário com perfis inválidos")
    void deveRetornarErroAoCriarUsuarioComPerfilesInvalidos() throws Exception {
        String usuarioRequest = """
            {
                "nome": "João da Silva",
                "email": "joao@email.com",
                "senha": "Senha@123",
                "perfis": [9999]
            }
            """;

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar erro ao criar usuário com campos vazios")
    void deveRetornarErroAoCriarUsuarioComCamposVazios() throws Exception {
        String usuarioRequest = """
            {
                "nome": "",
                "email": "joao@email.com",
                "senha": "Senha@123",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar erro ao criar usuário sem perfis (perfil vazio não encontrado)")
    void deveRetornarErroAoCriarUsuarioSemPerfis() throws Exception {
        String usuarioRequest = """
            {
                "nome": "João da Silva",
                "email": "joao@email.com",
                "senha": "Senha@123",
                "perfis": []
            }
            """;

        mockMvc.perform(post("/usuarios/criar")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("Deve atualizar usuário mesmo com email duplicado (sem validação)")
    void deveAtualizarUsuarioComEmailDuplicado() throws Exception {
        Usuario usuario1 = new Usuario("João da Silva", "joao@email.com", "senha123");
        usuario1 = usuarioRepository.salvar(usuario1);

        Usuario usuario2 = new Usuario("Maria Souza", "maria@email.com", "senha456");
        usuario2 = usuarioRepository.salvar(usuario2);

        String usuarioUpdateRequest = """
            {
                "nome": "Maria Atualizada",
                "email": "joao@email.com",
                "senha": "NovaSenha@456",
                "perfis": [%d]
            }
            """.formatted(perfilAdmin.getId());

        mockMvc.perform(put("/usuarios/{id}", usuario2.getId())
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(APPLICATION_JSON)
                .content(usuarioUpdateRequest))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }
}

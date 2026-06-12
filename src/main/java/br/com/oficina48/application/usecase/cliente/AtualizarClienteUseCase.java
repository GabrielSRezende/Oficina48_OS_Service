package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

import java.util.Objects;

public class AtualizarClienteUseCase {

    private final ClienteRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final BuscarClientePorIdUseCase buscarClientePorIdUseCase;
    private final ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase;

    public AtualizarClienteUseCase(ClienteRepository repository, UsuarioRepository usuarioRepository, BuscarClientePorIdUseCase buscarClientePorIdUseCase, ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.buscarClientePorIdUseCase = buscarClientePorIdUseCase;
        this.validarClientesComMesmoUsuarioUseCase = validarClientesComMesmoUsuarioUseCase;
    }

    public Cliente executar(Long id, Cliente cliente) {

        Cliente clienteEncontrado = buscarClientePorIdUseCase.executar(id);

        clienteEncontrado.setNome(cliente.getNome());
        clienteEncontrado.setDocumento(cliente.getDocumento());
        clienteEncontrado.setTelefone(cliente.getTelefone());

        if (cliente.getUsuario().getId() != null) {
            Usuario usuario = usuarioRepository.buscarPorId(cliente.getUsuario().getId())
                    .orElseThrow(() ->
                            new EntityNotFoundException("Usuário com id [%s] não encontrado", cliente.getUsuario().getId())
                    );

            if(!Objects.equals(clienteEncontrado.getUsuario().getId(), cliente.getUsuario().getId())){
                validarClientesComMesmoUsuarioUseCase.executar(cliente.getUsuario().getId());
            }

            clienteEncontrado.setUsuario(usuario);
        }

        return this.repository.salvar(clienteEncontrado);
    }
}

package br.com.oficina48.application.usecase.cliente;

import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.repository.ClienteRepository;
import br.com.oficina48.domain.repository.UsuarioRepository;
import br.com.oficina48.infrastructure.exception.BusinessException;
import br.com.oficina48.infrastructure.exception.EntityAlreadyExistsException;
import br.com.oficina48.infrastructure.exception.EntityNotFoundException;

import br.com.oficina48.infrastructure.util.DateUtils;

import java.time.LocalDateTime;

public class CriarClienteUseCase {

    private final ClienteRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase;

    public CriarClienteUseCase(ClienteRepository repository, UsuarioRepository usuarioRepository, ValidarClientesComMesmoUsuarioUseCase validarClientesComMesmoUsuarioUseCase) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.validarClientesComMesmoUsuarioUseCase = validarClientesComMesmoUsuarioUseCase;
    }

    public Cliente executar(Cliente cliente) {

        if (repository.buscarPorDocumento(cliente.getDocumento()).isPresent()) {
            throw new EntityAlreadyExistsException(
                    "Já existe cliente com este documento",
                    cliente.getDocumento()
            );
        }

        if (cliente.getUsuario() == null) {
            throw new BusinessException("Cliente deve possuir um usuário");
        }

        Usuario usuario = usuarioRepository.buscarPorId(cliente.getUsuario().getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Usuário com id [%s] não encontrado", cliente.getUsuario().getId())
                );

        validarClientesComMesmoUsuarioUseCase.executar(cliente.getUsuario().getId());

        cliente.setUsuario(usuario);
        cliente.setDataCadastro(LocalDateTime.now(DateUtils.DEFAULT_ZONE_ID));

        return repository.salvar(cliente);
    }
}

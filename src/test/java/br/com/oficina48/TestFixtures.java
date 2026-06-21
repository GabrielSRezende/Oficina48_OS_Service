package br.com.oficina48;

import br.com.oficina48.domain.enums.Combustivel;
import br.com.oficina48.domain.enums.Cor;
import br.com.oficina48.domain.enums.StatusOrdemServico;
import br.com.oficina48.domain.model.Cliente;
import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.OrdemServico;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.model.Perfil;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.model.Usuario;
import br.com.oficina48.domain.model.Veiculo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static Perfil perfil(Long id, String nome) {
        return new Perfil(id, nome);
    }

    public static Usuario usuario(Long id) {
        Usuario usuario = new Usuario("Usuario Teste", "usuario" + id + "@teste.com", "senha123", new HashSet<>());
        usuario.setId(id);
        return usuario;
    }

    public static Cliente cliente(Long id, Usuario usuario) {
        Cliente cliente = new Cliente("Cliente Teste", "70488722500", "11999999999");
        cliente.setId(id);
        cliente.setUsuario(usuario);
        return cliente;
    }

    public static Veiculo veiculo(Long id, Cliente cliente) {
        Veiculo veiculo = new Veiculo(
                "Ford",
                "Fiesta",
                2015,
                "BRA2E19",
                Cor.AZUL,
                Combustivel.FLEX,
                20000,
                "12345678901",
                cliente
        );
        veiculo.setId(id);
        return veiculo;
    }

    public static Servico servico(Long id) {
        return new Servico(id, "Servico " + id, "Descricao " + id, new BigDecimal("100.00"));
    }

    public static Peca peca(Long id) {
        Peca peca = new Peca("Peca " + id, "COD-" + id, new BigDecimal("50.00"), 10);
        peca.setId(id);
        return peca;
    }

    public static Insumo insumo(Long id) {
        Insumo insumo = new Insumo("Insumo " + id, "L", new BigDecimal("20.00"), new BigDecimal("15.00"));
        insumo.setId(id);
        return insumo;
    }

    public static OrdemServico ordemServico(Long id, StatusOrdemServico status, Veiculo veiculo) {
        OrdemServico ordemServico = new OrdemServico();
        ordemServico.setId(id);
        ordemServico.setStatus(status);
        ordemServico.setVeiculo(veiculo);
        ordemServico.setDataAbertura(LocalDateTime.now().minusDays(1));
        ordemServico.setDataUltimaAlteracao(LocalDateTime.now().minusHours(1));
        return ordemServico;
    }
}

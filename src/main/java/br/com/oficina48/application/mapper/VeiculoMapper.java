package br.com.oficina48.application.mapper;

import br.com.oficina48.domain.model.Veiculo;
import br.com.oficina48.infrastructure.entity.VeiculoEntity;
import org.springframework.stereotype.Component;

@Component
public class VeiculoMapper {

    private final ClienteMapper clienteMapper;

    public VeiculoMapper(ClienteMapper clienteMapper) {
        this.clienteMapper = clienteMapper;
    }

    public VeiculoEntity toEntity(Veiculo veiculo) {
        if (veiculo == null) {
            return null;
        }

        VeiculoEntity entity = new VeiculoEntity();

        entity.setId(veiculo.getId());
        entity.setMarca(veiculo.getMarca());
        entity.setModelo(veiculo.getModelo());
        entity.setAno(veiculo.getAno());
        entity.setPlaca(veiculo.getPlaca());
        entity.setCor(veiculo.getCor());
        entity.setCombustivel(veiculo.getCombustivel());
        entity.setQuilometragem(veiculo.getQuilometragem());
        entity.setRenavam(veiculo.getRenavam()); // novo campo
        entity.setCliente(clienteMapper.toEntity(veiculo.getCliente())); // novo campo

        return entity;
    }

    public Veiculo toModel(VeiculoEntity entity) {
        if (entity == null) {
            return null;
        }

        Veiculo veiculo = new Veiculo();

        veiculo.setId(entity.getId());
        veiculo.setMarca(entity.getMarca());
        veiculo.setModelo(entity.getModelo());
        veiculo.setAno(entity.getAno());
        veiculo.setPlaca(entity.getPlaca());
        veiculo.setCor(entity.getCor());
        veiculo.setCombustivel(entity.getCombustivel());
        veiculo.setQuilometragem(entity.getQuilometragem());
        veiculo.setRenavam(entity.getRenavam());
        veiculo.setCliente(clienteMapper.toModel(entity.getCliente()));

        return veiculo;
    }
}

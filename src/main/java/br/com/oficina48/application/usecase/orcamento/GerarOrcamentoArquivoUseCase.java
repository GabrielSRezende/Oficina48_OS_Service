package br.com.oficina48.application.usecase.orcamento;

import br.com.oficina48.application.dto.OrcamentoArquivoDto;
import br.com.oficina48.application.gateway.OrcamentoFileWriter;
import org.springframework.stereotype.Service;

@Service
public class GerarOrcamentoArquivoUseCase {

    private final OrcamentoFileWriter fileWriter;

    public GerarOrcamentoArquivoUseCase(OrcamentoFileWriter fileWriter) {
        this.fileWriter = fileWriter;
    }

    public void gerar(OrcamentoArquivoDto dto) {
        fileWriter.salvar(dto);
    }
}

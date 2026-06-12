package br.com.oficina48.application.gateway;

import br.com.oficina48.application.dto.OrcamentoArquivoDto;

public interface OrcamentoFileWriter {
    void salvar(OrcamentoArquivoDto dto);
}

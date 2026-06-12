package br.com.oficina48.infrastructure.util;

import br.com.oficina48.application.dto.OrcamentoArquivoDto;
import br.com.oficina48.application.gateway.OrcamentoFileWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class OrcamentoTxtFileWriterUtils implements OrcamentoFileWriter {

    @Value("${orcamento.output-path}")
    private String outputPath;

    @Override
    public void salvar(OrcamentoArquivoDto dto) {
        try {
            Path dir = Path.of(outputPath);
            Files.createDirectories(dir);

            Path path = dir.resolve(
                    "orcamento-os-" + dto.ordemServicoId() + ".txt"
            );

            StringBuilder sb = new StringBuilder();
            sb.append("Ordem de Serviço: ").append(dto.ordemServicoId()).append("\n");
            sb.append("Cliente: ").append(dto.nomeCliente()).append("\n\n");

            sb.append("SERVIÇOS\n");
            dto.servicos().forEach(i ->
                    sb.append("- ")
                            .append(i.nome())
                            .append(" | Qtd: ").append(i.quantidade())
                            .append(" | Subtotal: ").append(i.subtotal())
                            .append("\n")
            );

            sb.append("\nPEÇAS\n");
            dto.pecas().forEach(i ->
                    sb.append("- ")
                            .append(i.nome())
                            .append(" | Qtd: ").append(i.quantidade())
                            .append(" | Subtotal: ").append(i.subtotal())
                            .append("\n")
            );

            sb.append("\nINSUMOS\n");
            dto.insumos().forEach(i ->
                    sb.append("- ")
                            .append(i.nome())
                            .append(" | Qtd: ").append(i.quantidade())
                            .append(" | Subtotal: ").append(i.subtotal())
                            .append("\n")
            );

            sb.append("\nVALOR TOTAL: ").append(dto.valorTotal());

            Files.writeString(path, sb.toString());

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar arquivo de orçamento", e);
        }
    }
}
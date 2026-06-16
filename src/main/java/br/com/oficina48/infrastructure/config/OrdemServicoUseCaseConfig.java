package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.insumo.BuscarInsumoPorIdUseCase;
import br.com.oficina48.application.usecase.orcamento.GerarOrcamentoArquivoUseCase;
import br.com.oficina48.application.usecase.ordemservico.*;
import br.com.oficina48.application.usecase.peca.BuscarPecaPorIdUseCase;
import br.com.oficina48.application.usecase.servico.BuscarServicoPorIdUseCase;
import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdemServicoUseCaseConfig {

    @Bean
    public CriarOrdemServicoUseCase criarOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase,
            BuscarPecaPorIdUseCase buscarPecaPorIdUseCase, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        return new CriarOrdemServicoUseCase(repository, buscarVeiculoPorIdUseCase, buscarServicoPorIdUseCase,
                buscarPecaPorIdUseCase, buscarInsumoPorIdUseCase);
    }

    @Bean
    public ListarOrdensServicoUseCase listarOrdensServicoUseCase(OrdemServicoRepository repository) {
        return new ListarOrdensServicoUseCase(repository);
    }

    @Bean
    public BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase(OrdemServicoRepository repository) {
        return new BuscarOrdemServicoPorIdUseCase(repository);
    }

    @Bean
    public AdicionarItensOrdemServicoUseCase adicionarItensOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            AdicionarServicosOrdemServicoUseCase adicionarServicosOrdemServicoUseCase,
            AdicionarPecasOrdemServicoUseCase adicionarPecasOrdemServicoUseCase,
            AdicionarInsumosOrdemServicoUseCase adicionarInsumosOrdemServicoUseCase) {
        return new AdicionarItensOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase,
                adicionarServicosOrdemServicoUseCase, adicionarPecasOrdemServicoUseCase,
                adicionarInsumosOrdemServicoUseCase);
    }

    @Bean
    public AdicionarServicosOrdemServicoUseCase adicionarServicosOrdemServicoUseCase(
            BuscarServicoPorIdUseCase buscarServicoPorIdUseCase) {
        return new AdicionarServicosOrdemServicoUseCase(buscarServicoPorIdUseCase);
    }

    @Bean
    public AdicionarPecasOrdemServicoUseCase adicionarPecasOrdemServicoUseCase(
            BuscarPecaPorIdUseCase buscarPecaPorIdUseCase) {
        return new AdicionarPecasOrdemServicoUseCase(buscarPecaPorIdUseCase);
    }

    @Bean
    public AdicionarInsumosOrdemServicoUseCase adicionarInsumosOrdemServicoUseCase(
            BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase) {
        return new AdicionarInsumosOrdemServicoUseCase(buscarInsumoPorIdUseCase);
    }

    @Bean
    public EditarOrdemServicoUseCase editarOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase, BuscarServicoPorIdUseCase buscarServicoPorIdUseCase,
            BuscarPecaPorIdUseCase buscarPecaPorIdUseCase, BuscarInsumoPorIdUseCase buscarInsumoPorIdUseCase,
            OrdemServicoRepository repository) {
        return new EditarOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase, buscarVeiculoPorIdUseCase,
                buscarServicoPorIdUseCase, buscarPecaPorIdUseCase, buscarInsumoPorIdUseCase, repository);
    }

    @Bean
    public AguardarAprovacaoOrdemServicoUseCase aguardarAprovacaoOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new AguardarAprovacaoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public IniciarExecucaoOrdemServicoUseCase iniciarExecucaoOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new IniciarExecucaoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public FinalizarOrdemServicoUseCase finalizarOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new FinalizarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public EntregarOrdemServicoUseCase entregarOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new EntregarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public AvancarStatusOrdemServicoUseCase avancarStatusOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new AvancarStatusOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public BuscarTodasOSClienteOrdemServicoUseCase buscarTodasOSClienteOrdemServicoUseCase(
            BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase, OrdemServicoRepository repository) {
        return new BuscarTodasOSClienteOrdemServicoUseCase(buscarUsuarioPorEmailUseCase, repository);
    }

    @Bean
    public BuscarOrdemServicoClienteUseCase buscarOrdemServicoClienteUseCase(
            BuscarUsuarioPorEmailUseCase buscarUsuarioPorEmailUseCase, OrdemServicoRepository repository) {
        return new BuscarOrdemServicoClienteUseCase(buscarUsuarioPorEmailUseCase, repository);
    }

    @Bean
    public GerarOrcamentoArquivoOrdemServicoUseCase gerarOrcamentoArquivoOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            GerarOrcamentoArquivoUseCase gerarOrcamentoArquivoUseCase) {
        return new GerarOrcamentoArquivoOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase,
                gerarOrcamentoArquivoUseCase);
    }

    @Bean
    public DeletarOrdemServicoUseCase deletarOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, OrdemServicoRepository repository) {
        return new DeletarOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase, repository);
    }

    @Bean
    public ListarTempoMedioServicosOrdemServicoUseCase listarTempoMedioServicosOrdemServicoUseCase(
            OrdemServicoRepository repository) {
        return new ListarTempoMedioServicosOrdemServicoUseCase(repository);
    }

    @Bean
    public ConsultarStatusOrdemServicoUseCase consultarStatusOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new ConsultarStatusOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public AprovarOrcamentoOdemServicoUseCase aprovarOrcamentoOdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {

        return new AprovarOrcamentoOdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );
    }

    @Bean
    public RecusarOrcamentoOrdemServicoUseCase recusarOrcamentoOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new RecusarOrcamentoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public ListarOrdensServicoAtivasOrdenadasUseCase listarOrdensServicoAtivasOrdenadasUseCase(
            OrdemServicoRepository repository) {
        return new ListarOrdensServicoAtivasOrdenadasUseCase(repository);
    }

    @Bean
    public IniciarDiagnosticoOrdemServicoUseCase iniciarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {

        return new IniciarDiagnosticoOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );
    }

    @Bean
    public FinalizarDiagnosticoOrdemServicoUseCase finalizarDiagnosticoOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {

        return new FinalizarDiagnosticoOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer
        );
    }

    @Bean
    public CancelarOrdemServicoUseCase cancelarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {

        return new CancelarOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase
        );
    }
}
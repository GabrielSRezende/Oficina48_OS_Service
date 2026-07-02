package br.com.oficina48.infrastructure.config;

import br.com.oficina48.application.usecase.ordemservico.*;
import br.com.oficina48.application.service.OrcamentoTotalCalculatorService;
import br.com.oficina48.application.usecase.usuario.BuscarUsuarioPorEmailUseCase;
import br.com.oficina48.application.usecase.veiculo.BuscarVeiculoPorIdUseCase;
import br.com.oficina48.domain.repository.OrdemServicoRepository;
import br.com.oficina48.infrastructure.messaging.producer.SqsProducer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrdemServicoUseCaseConfig {

    @Bean
    public CriarOrdemServicoUseCase criarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase) {
        return new CriarOrdemServicoUseCase(repository, buscarVeiculoPorIdUseCase);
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
    public EditarOrdemServicoUseCase editarOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            BuscarVeiculoPorIdUseCase buscarVeiculoPorIdUseCase,
            OrdemServicoRepository repository) {
        return new EditarOrdemServicoUseCase(
                buscarOrdemServicoPorIdUseCase,
                buscarVeiculoPorIdUseCase,
                repository);
    }

    @Bean
    public AguardarAprovacaoOrdemServicoUseCase aguardarAprovacaoOrdemServicoUseCase(OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new AguardarAprovacaoOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase);
    }

    @Bean
    public FinalizarOrdemServicoUseCase finalizarOrdemServicoUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase,
            SqsProducer sqsProducer) {
        return new FinalizarOrdemServicoUseCase(repository, buscarOrdemServicoPorIdUseCase, sqsProducer);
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
    public DeletarOrdemServicoUseCase deletarOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase, OrdemServicoRepository repository) {
        return new DeletarOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase, repository);
    }

    @Bean
    public ConsultarStatusOrdemServicoUseCase consultarStatusOrdemServicoUseCase(
            BuscarOrdemServicoPorIdUseCase buscarOrdemServicoPorIdUseCase) {
        return new ConsultarStatusOrdemServicoUseCase(buscarOrdemServicoPorIdUseCase);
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
            SqsProducer sqsProducer,
            OrcamentoTotalCalculatorService calculatorService) {
        return new FinalizarDiagnosticoOrdemServicoUseCase(
                repository,
                buscarOrdemServicoPorIdUseCase,
                sqsProducer,
                calculatorService
        );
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
    public TratarFalhaExecutionUseCase tratarFalhaExecutionUseCase(
            OrdemServicoRepository repository,
            BuscarOrdemServicoPorIdUseCase useCase,
            SqsProducer sqsProducer
    ) {
        return new TratarFalhaExecutionUseCase(
                repository, useCase, sqsProducer
        );
    }
}

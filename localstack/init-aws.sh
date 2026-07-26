#!/bin/bash

echo "Criando filas SQS..."

queues=(
"diagnostico-solicitado"
"diagnostico-finalizado"
"orcamento-solicitado"
"orcamento-aprovado"
"orcamento-reprovado"
"execucao-solicitada"
"execucao-finalizada"
"faturamento-solicitado"
"faturamento-concluido"
"falha-pagamento"
)


for queue in "${queues[@]}"
do
    awslocal sqs create-queue \
        --queue-name $queue

    echo "Criada fila: $queue"
done


echo "Filas criadas com sucesso!"
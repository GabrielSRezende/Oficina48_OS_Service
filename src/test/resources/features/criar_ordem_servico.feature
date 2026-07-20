# language: pt
Funcionalidade: Criacao de ordem de servico

  Cenario: Criar ordem de servico com sucesso
    Dado que existe um veiculo valido cadastrado
    Quando eu envio uma requisicao para criar uma ordem de servico
    Entao a ordem de servico e criada com sucesso

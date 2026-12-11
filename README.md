# Dashboard de Controle para Lavação Automotiva

Aplicação desktop para apoiar o controle e a operação de uma lavação automotiva. O projeto será desenvolvido em Java, com interface gráfica em JavaFX e persistência local em SQLite.

## Objetivos

O dashboard será o ponto central para acompanhar a rotina da lavação. A ideia é reunir, em uma única aplicação:

- visão geral do movimento e dos serviços;
- cadastro e consulta de clientes e veículos;
- controle dos serviços realizados;
- acompanhamento de pagamentos e do histórico de atendimentos.

As funcionalidades e os fluxos serão detalhados e implementados ao longo do desenvolvimento.

## Tecnologias

- **Java** — linguagem da aplicação;
- **JavaFX** — interface desktop;
- **SQLite** — banco de dados local;
- **Visual Studio Code** — ambiente de desenvolvimento.

## Desenvolvimento

Pré-requisitos: JDK 17 ou superior, Maven 3.8 ou superior e um ambiente gráfico compatível com JavaFX.

Na raiz do projeto, execute:

```sh
mvn javafx:run
```

O Maven baixa as dependências necessárias. Para executar os testes:

```sh
mvn test
```

A tela permite cadastrar clientes com nome obrigatório e telefone e e-mail opcionais, além de listar, editar e excluir registros. Selecione um cliente na lista e use **Editar selecionado** para carregar seus dados no formulário ou **Excluir selecionado** para removê-lo após confirmação. Use **Limpar formulário** para cancelar uma edição e **Atualizar lista** para consultar novamente o banco. A interface se ajusta ao tamanho da janela e pode ser rolada quando necessário.

Os dados são gravados no SQLite. O cadastro segue MVC: o FXML define a interface, o controlador trata as ações e o modelo e repositório cuidam dos dados.

## Dados locais

O banco `lavacao.db` é criado no diretório de execução da aplicação, normalmente a raiz do projeto. Ele deve permanecer local e não ser enviado ao repositório. O `.gitignore` exclui arquivos de banco de dados e seus arquivos auxiliares.

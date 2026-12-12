# Tarefa Final POO — Comércio eletrônico

Aplicação de comércio eletrônico em Java com Javelit, JBang e Maven, mantendo as camadas `model`, `service` e `template` do projeto Lista POO 12B.

## Requisitos

- JDK 25 ou superior
- [JBang](https://www.jbang.dev/)
- Maven

## Executar

Na raiz do projeto:

```powershell
jbang src/main/java/App.java
```

Abra [http://localhost:8080](http://localhost:8080). A conta administrativa inicial é `admin` / `1234`.

Os dados ficam em `data/comercio.json`; imagens enviadas no cadastro de produtos ficam em `data/imagens`. São aceitos arquivos JPG, PNG e WEBP de até 5 MB. O carrinho é persistido e restaurado quando a sessão do cliente é recarregada.

## Funcionalidades

- Catálogo em cartões; imagens de produtos no catálogo, carrinho e histórico de compras, com ilustração padrão para produtos sem foto cadastrada.
- Busca de produtos por nome ou descrição e filtro por categoria.
- Abertura de conta como cliente ou entregador e edição do perfil.
- Gerenciamento administrativo de entregadores.
- Atribuição de pedidos a entregadores e acompanhamento dos estados `Pedido realizado`, `Pedido enviado` e `Pedido entregue`.
- Visualização das entregas atribuídas e confirmação de entrega pelo entregador.

Pedidos iniciam em `Pedido realizado`. O administrador atribui um entregador e pode marcar o pedido como `Pedido enviado`; o entregador atribuído confirma a entrega como `Pedido entregue`.

## Diagramas entregáveis

- [Diagrama de casos de uso](./docs/diagrama-casos-de-uso.puml)
- [Diagrama de classes de domínio](./docs/diagrama-classes-dominio.puml)

Os arquivos `.puml` são fontes PlantUML editáveis. Podem ser renderizados como SVG ou PNG com uma extensão PlantUML no VS Code para inclusão em slides ou exportação em PDF.

## Verificação

```powershell
mvn test
jbang AppTest.java
```

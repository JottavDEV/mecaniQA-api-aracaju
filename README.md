# mecaniQA API — OAT 4

API REST da oficina fictícia mecaniQA, disciplina Desenvolvimento Web Orientado a Objetos (Unex, Aracaju). Evolução da OAT 3 para Spring Data JPA, Hibernate e MySQL com apoio de IA generativa.

## Equipe

- João Victor Carvalho de Oliveira
- Kaio Santos de Oliveira
- Marco Antonio Almeida Silva
- Nivton Amaral Alves
- Robert de Araújo Costa

## Tecnologias

Java 21, Spring Boot 4.1.0, Spring Web MVC, Bean Validation, Spring Data JPA, Hibernate, MySQL 8+ e Gradle Wrapper 9.5.1 (versões do projeto original preservadas).

## Arquitetura

`Controller → Service → Repository (JpaRepository) → Hibernate → MySQL`

- Controllers recebem e devolvem DTOs; não acessam repositórios nem entidades diretamente.
- Services são beans com injeção por construtor; transações de leitura são `readOnly`, e operações de escrita usam `@Transactional`.
- DTO Mappers são beans `@Component`. Conversão para resposta ocorre dentro da transação, inclusive para relacionamentos lazy. Open Session in View está desabilitado.
- Repositórios são interfaces `@Repository` que estendem `JpaRepository`. Consultas derivadas preservam a ordenação das listagens e verificam referências antes de exclusões.
- `GlobalExceptionHandler` centraliza erros em JSON (`timestamp`, `status`, `erro`, `mensagem`, `caminho`). Os erros de regra de negócio e referência inválida mantêm HTTP 400; recurso não encontrado na URL retorna 404; outras violações de integridade retornam 409; falhas de persistência retornam 500.
- O esquema original é preservado: `peca`, `servico`, `ordem_servico`, `ordem_servico_servico`, `pedido_pecas`, `item_pedido`. A associação OS/serviço usa `@ManyToMany`; o pedido usa `@OneToMany` com seus itens, cada item usa `@ManyToOne` para pedido e peça. Não há cascade de remoção para serviços ou peças compartilhados.
- Datas geradas pela aplicação; valores monetários persistidos como `BigDecimal` em `DECIMAL(10,2)`, com DTOs originais preservados.
- A ordem de serviços dentro da OS não é garantida pelo mapeamento many-to-many; não foi criada uma coluna de ordenação para evitar modificar o esquema original. Os itens de pedido continuam ordenados por ID.

## Executar no Windows

1. Instale Java 21 e MySQL 8+, confirme `java -version` e que o serviço MySQL está ativo.
2. Em banco novo/vazio, execute `database/mecaniqa.sql` pelo MySQL Workbench. **Atenção: o script apaga e recria as tabelas. Não execute em banco com dados que deseja preservar.** Em banco já existente com o esquema da OAT 3, não é necessário rodar o script.
3. No PowerShell, na raiz do projeto:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "SUA_SENHA_DO_MYSQL"
.\gradlew.bat clean test
.\gradlew.bat bootRun
```

`DB_URL` pode ser configurada para outro host/porta/banco. A aplicação usa `ddl-auto=validate` por padrão, para evitar mudanças automáticas no esquema existente. Em banco novo, pode-se usar `JPA_DDL_AUTO=update` após criar o banco, mas o script SQL é recomendado para manter as restrições e dados iniciais da OAT 3. Para ver SQL gerado, defina `JPA_SHOW_SQL=true`.

## Testes

A API estará em `http://localhost:8080`. Em outro PowerShell, execute `powershell -ExecutionPolicy Bypass -File .\tests\smoke-api.ps1` com a aplicação em execução e um banco de teste. O script cria seus próprios registros, percorre todos os endpoints e tenta removê-los no final. Use somente em ambiente de teste. O teste `ApiApplicationTests` verifica inicialização do contexto Spring contra o MySQL configurado.

Os arquivos de `apresentacoes/` são materiais históricos das OATs anteriores; não representam a nova implementação. O script de testes da OAT 4 cobre as rotas atuais.

### Validação em 02/12/2026

- Compilação e testes Gradle: `BUILD SUCCESSFUL`.
- Inicialização da API com Java 21 e conexão ao MySQL 8.0.46 confirmadas.
- Testes HTTP do script `smoke-api.ps1`: 30 verificações aprovadas, incluindo operações CRUD, validações e respostas de erro.

Esses resultados foram obtidos em ambiente local de desenvolvimento e não substituem testes adicionais de segurança, carga ou produção.

## Rotas da API (Endpoints)

Todas as rotas recebem e devolvem JSON, sob o prefixo `/api`. Não há autenticação. As respostas de erro tratadas pela API usam o JSON padronizado pelo `GlobalExceptionHandler`, inclusive para validação de campos.

### `/api/pecas`

Controller: `PecaController`

| Método | Rota | Descrição | Sucesso | Erros possíveis |
|---|---|---|---|---|
| POST | `/api/pecas` | Cadastra uma peça (`PecaRequestDTO`). | `201` + peça criada | `400` dados inválidos |
| GET | `/api/pecas` | Lista todas as peças. | `200` + lista | `500` erro de banco |
| GET | `/api/pecas/{codigoSKU}` | Busca uma peça. | `200` | `404` não existe |
| PUT | `/api/pecas/{codigoSKU}` | Atualiza uma peça. | `200` | `400` inválido; `404` não existe |
| DELETE | `/api/pecas/{codigoSKU}` | Remove uma peça. | `204` | `404` não existe; `400` peça usada em um pedido |

Exemplo de corpo para `POST /api/pecas`:

```json
{
  "nome": "Pastilha de Freio",
  "codigobarras": 7891234567890,
  "fornecedor": "Bosch",
  "quantidade": 50,
  "precoCusto": 45.90,
  "precoVenda": 89.90,
  "tamanho": "Padrão",
  "cor": "Preta",
  "categoriaPeca": "FREIOS"
}
```

### `/api/servicos`

Controller: `ServicoController`

| Método | Rota | Descrição | Sucesso | Erros possíveis |
|---|---|---|---|---|
| POST | `/api/servicos` | Cadastra um serviço (`ServicoRequestDTO`). | `201` + serviço criado | `400` dados inválidos |
| GET | `/api/servicos` | Lista todos os serviços. | `200` + lista | `500` erro de banco |
| GET | `/api/servicos/{codigoServico}` | Busca um serviço. | `200` | `404` não existe |
| PUT | `/api/servicos/{codigoServico}` | Atualiza um serviço. | `200` | `400` inválido; `404` não existe |
| DELETE | `/api/servicos/{codigoServico}` | Remove um serviço. | `204` | `404` não existe; `400` serviço usado em uma OS |

Exemplo de corpo para `POST /api/servicos`:

```json
{
  "nomeServico": "Manutenção Preventiva",
  "descricaoServico": "Revisão geral de itens de desgaste",
  "tempoEstimadoMinutos": 120,
  "custoTabelado": 150.00
}
```

### `/api/ordens-servico`

Controller: `OrdemServicoController`

| Método | Rota | Descrição | Sucesso | Erros possíveis |
|---|---|---|---|---|
| POST | `/api/ordens-servico` | Abre uma OS (`OrdemServicoRequestDTO`). | `201` + OS criada | `400` dados inválidos ou serviço informado não existe |
| GET | `/api/ordens-servico` | Lista as OS. | `200` + lista | `500` erro de banco |
| GET | `/api/ordens-servico/{codigoOS}` | Busca uma OS. | `200` | `404` não existe |
| PATCH | `/api/ordens-servico/{codigoOS}/status` | Muda o status da OS. | `200` | `404` não existe; `400` status inválido |
| DELETE | `/api/ordens-servico/{codigoOS}` | Remove uma OS. | `204` | `404` não existe |

Exemplos de corpo:

```json
{ "clienteNome": "Maria", "veiculo": "Gol 2018", "descricaoProblema": "Barulho no freio", "codigosServicos": [1, 2] }
```
```json
{ "status": "EM_EXECUCAO" }
```

### `/api/pedidos-pecas`

Controller: `PedidoPecasController`

| Método | Rota | Descrição | Sucesso | Erros possíveis |
|---|---|---|---|---|
| POST | `/api/pedidos-pecas` | Cria um pedido com itens (`PedidoPecasRequestDTO`). | `201` + pedido criado | `400` dados inválidos ou peça informada não existe |
| GET | `/api/pedidos-pecas` | Lista os pedidos. | `200` + lista | `500` erro de banco |
| GET | `/api/pedidos-pecas/{codigoPedido}` | Busca um pedido. | `200` | `404` não existe |
| POST | `/api/pedidos-pecas/{codigoPedido}/itens` | Adiciona um item ao pedido. | `200` + pedido atualizado | `404` pedido não existe; `400` peça inexistente ou dado inválido |
| PATCH | `/api/pedidos-pecas/{codigoPedido}/status` | Muda o status do pedido. | `200` | `404` não existe; `400` status inválido |
| DELETE | `/api/pedidos-pecas/{codigoPedido}` | Remove um pedido. | `204` | `404` não existe |

Exemplos de corpo:

```json
{ "itens": [ { "codigoSKU": 1, "quantidade": 2 } ] }
```
```json
{ "codigoSKU": 2, "quantidade": 1 }
```
```json
{ "status": "PENDENTE_PAGAMENTO" }
```

---

## Validação da migração

A migração foi revisada estaticamente. A compilação Gradle e a execução com MySQL não foram concluídas no ambiente de geração porque não havia acesso ao download do Gradle nem servidor MySQL. Execute os comandos e testes acima antes da entrega na branch `main` do repositório original.

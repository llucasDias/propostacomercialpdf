# 📄 Proposta Comercial – Geração de PDF (Spring Boot + Protheus)

Este projeto tem como objetivo gerar a proposta comercial do ERP TOTVS Protheus.

* Integração direta com banco Protheus
* Geração de PDF usando **iText (lowagie)**

---

## Arquitetura

```
Controller (View / REST)
   ↓
Service (Regras de negócio)
   ↓
Repository (Consultas Protheus)
   ↓
Banco de Dados (TOTVS Protheus)
```

Além disso:

* `DTOs` são usados para transporte de dados
* `Util` concentra funções auxiliares
* `PDF Service` isola toda a lógica de geração do PDF

---

##  Configuração de DataSource (Protheus)

O projeto utiliza **DataSource dedicado** para o banco do Protheus.

Classe responsável:

* `DataSourceConfig`

Ela lê as configurações a partir do `application.yml / application.properties` usando o prefixo:

```
app.datasource.protheus
```

---

## ️ Repositories

### 📌 PropostaRepository

Responsável por buscar:

* Dados principais da proposta
* Cliente
* Vendedor
* Condição de pagamento

Características:

* Uso direto de `JdbcTemplate`
* Query SQL explícita (padrão Protheus)
* Retorno (`List<Map<String,Object>>`)

---

###  ProdutoRepository

Responsável por buscar:

* Itens da proposta
* Última revisão válida
* Informações fiscais (IPI / ICMS / NCM)

Características:

* Ordenação por item
* Filtro de registros não deletados (`D_E_L_E_T_ = ''`)

---

##  Services

###  PropostaService

Responsável por:

* Orquestrar a busca da proposta
* Validar existência
* Converter dados crus em `PropostaDto`

Regra importante:

* Caso a proposta não exista, lança `RuntimeException`

> Essa exceção **é tratada no controller de view**, evitando erro 500 para o usuário final.

---

###  ProdutoService

Responsável por:

* Buscar itens da proposta
* Converter cada item para `ProdutoDto`
* Garantir consistência dos dados

---

###  CalculoPropostaService

Responsável por:

* Calcular totais
* Centralizar regras matemáticas
* Evitar lógica espalhada pelo projeto

Retorna:

* `TotalDto`

---

##  Geração de PDF

###  PdfPropostaService

Este é o **coração visual do projeto**.

Responsabilidades:

* Criar documento PDF
* Montar tabelas de itens
* Calcular e exibir totais
* Criar cabeçalho e rodapé fixos


> Toda a lógica de PDF fica **isolada**, facilitando manutenção e evolução.

---

##  Controllers

###  PropostaViewController (MVC)

Responsável pela **interface web**:

* Tela inicial
* Busca da proposta
* Exibição de erro amigável

Destaque:

* Tratamento de erro feito com `try/catch`

---

###  PropostaPdfController (REST)

Responsável por:

* Expor endpoint `/api/propostas/{numero}/pdf`
* Retornar o PDF inline

---

## Frontend (Thymeleaf)

Tecnologias:
* Thymeleaf
* CSS puro

---

##  Tratamento de Erros

* Services lançam exceções
* Controllers de view tratam exceções
* Usuário recebe mensagens amigáveis

---

##  Autor

Projeto desenvolvido por **Lucas Dias da Silva** com foco em:

* Integração ERP Protheus
* Backend Java


---

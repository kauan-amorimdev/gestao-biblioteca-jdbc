# Gestão de Biblioteca (Java + JDBC)

Sistema de console para controlar o acervo, os usuários e os empréstimos de uma biblioteca escolar, feito **sem framework**: Java puro, JDBC e SQL escrito à mão.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-5-25A162?logo=junit5&logoColor=white)
![CI](https://github.com/kauan-amorimdev/gestao-biblioteca-jdbc/actions/workflows/ci.yml/badge.svg)

Fiz este projeto para entender o que acontece "por baixo" de frameworks como Spring Data e Hibernate: abrir conexão, montar `PreparedStatement`, mapear `ResultSet` para objetos e controlar transações com `commit` e `rollback`.

## Funcionalidades

- Cadastro e busca de livros, com controle de exemplares disponíveis
- Cadastro de usuários dos tipos **Aluno** e **Professor**, cada um com regras próprias
- Empréstimo com validações:
  - livro precisa ter exemplar disponível
  - aluno pode ter até **3** empréstimos ativos (prazo de **7 dias**)
  - professor pode ter até **5** (prazo de **15 dias**)
  - quem tem empréstimo atrasado não pode pegar outro livro
- Devolução com cálculo de multa (**R$ 1,00 por dia** de atraso)
- Relatórios: empréstimos ativos, atrasados e ranking dos livros mais emprestados

## Exemplo de uso

```
===== BIBLIOTECA =====
1 - Cadastrar livro
...
6 - Realizar empréstimo
Escolha uma opção: 6
ID do usuário: 1
ID do livro: 2
Empréstimo realizado! Devolver até 2026-12-10

Escolha uma opção: 10
1º Use a Cabeça! Java (Kathy Sierra) - 4 empréstimo(s)
2º Código Limpo (Robert C. Martin) - 2 empréstimo(s)
```

## Tecnologias

- Java 21
- JDBC + driver PostgreSQL
- PostgreSQL 16 (via Docker)
- JUnit 5 + H2 em memória (nos testes)
- Maven
- GitHub Actions (build e testes a cada push)

## Como rodar

Pré-requisitos: JDK 21+ e Docker.

```bash
git clone https://github.com/kauan-amorimdev/gestao-biblioteca-jdbc.git
cd gestao-biblioteca-jdbc

# sobe o PostgreSQL já com as tabelas e alguns dados de exemplo
docker compose up -d

# compila e executa o menu
./mvnw -q compile exec:java
```

A conexão usa por padrão `jdbc:postgresql://localhost:5432/biblioteca` com usuário e senha `postgres`. Para usar outro banco, defina as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`.

Para rodar os testes (não precisa de Docker, usam H2 em memória):

```bash
./mvnw test
```

## Modelo do banco

```mermaid
erDiagram
    USUARIOS ||--o{ EMPRESTIMOS : faz
    LIVROS ||--o{ EMPRESTIMOS : "é emprestado em"

    USUARIOS {
        bigint id PK
        varchar nome
        varchar matricula UK
        varchar email
        varchar tipo "ALUNO ou PROFESSOR"
    }
    LIVROS {
        bigint id PK
        varchar titulo
        varchar autor
        varchar isbn UK
        int ano_publicacao
        int quantidade_total
        int quantidade_disponivel
    }
    EMPRESTIMOS {
        bigint id PK
        bigint usuario_id FK
        bigint livro_id FK
        date data_emprestimo
        date data_prevista
        date data_devolucao
        numeric multa
    }
```

## Estrutura

```
src/main/java/br/edu/ifpb/biblioteca
├── model       # Livro, Usuario (abstrata), Aluno, Professor, Emprestimo
├── dao         # acesso ao banco com JDBC + controle de transação
├── service     # regras de negócio (limites, prazos, multa)
├── ui          # menu de console
└── exception
```

Algumas decisões:

- **`Usuario` é abstrata** e `Aluno`/`Professor` definem limite e prazo. Para criar um novo tipo de usuário basta uma nova subclasse, sem `if` espalhado pelo código.
- **Transações**: o empréstimo grava o registro e diminui o estoque na mesma transação. Se algo falhar no meio, a classe `Transacao` faz rollback e nada fica pela metade.
- **Estoque nunca negativo**: o `UPDATE` só diminui a quantidade se ainda houver exemplar (`WHERE quantidade_disponivel + ? >= 0`), o que evita problema com dois empréstimos ao mesmo tempo.
- **Datas testáveis**: o serviço recebe um `Clock`, então os testes conseguem simular "10 dias depois" para testar multa e atraso.

## O que aprendi

Trabalhar direto com JDBC me fez entender o que o JPA automatiza e por que `PreparedStatement` evita SQL Injection. A parte mais difícil foi garantir que empréstimo e estoque fossem atualizados juntos. Próximo passo: transformar as regras em uma API REST (fiz isso no projeto `agenda-servicos-api`).

## Autor

**Kauan Amorim Cordeiro** – estudante de Análise e Desenvolvimento de Sistemas no IFPB, campus Cajazeiras.

[GitHub](https://github.com/kauan-amorimdev)

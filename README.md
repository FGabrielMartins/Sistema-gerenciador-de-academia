# 🏋️ Sistema de Gerenciamento de Academia

Projeto desenvolvido para a disciplina de **Programação Orientada a Objetos**, com foco na aplicação de conceitos como **herança**, **classes abstratas**, **encapsulamento**, **associação entre classes**, **enumerações** e **manipulação de coleções**, por meio da implementação de um sistema de academia em ambiente de console.

O sistema permite o gerenciamento de **alunos**, **instrutores** e **pagamentos**, além de controlar a vigência das matrículas, o check-in dos alunos e a identificação de alunos inadimplentes.

---

## 📋 Visão geral

O projeto simula o funcionamento básico de uma academia, oferecendo as operações essenciais para cadastro, consulta e controle das entidades do sistema.

Entre os principais recursos implementados, estão:

- autenticação de usuários por login e senha
- diferenciação entre instrutores comuns e gerentes
- cadastro e manutenção de alunos e instrutores
- vínculo de cada aluno a um instrutor responsável
- controle de matrícula com data de início e de fim
- renovação de matrícula
- check-in liberado apenas para alunos ativos e com matrícula vigente
- registro de pagamentos com status (pendente, pago, atrasado)
- identificação automática de pagamentos atrasados e alunos inadimplentes

A execução é feita pela classe `Menu`, que hoje roda um cenário de demonstração no terminal.

---

## ✅ Funcionalidades

### Usuários
- criar usuário
- visualizar dados cadastrais
- editar informações
- autenticar (login e senha)
- desativar usuário
- listar todos os usuários do sistema (alunos e instrutores)

### Alunos
- cadastrar aluno vinculado a um instrutor
- visualizar dados do aluno e da matrícula
- editar informações
- vincular ou trocar o instrutor
- renovar matrícula
- verificar se a matrícula está vigente
- realizar check-in
- listar alunos
- listar alunos vinculados a um instrutor
- listar alunos inadimplentes
- excluir aluno

### Instrutores
- cadastrar instrutor com especialidade
- definir instrutor como gerente
- visualizar dados do instrutor
- editar informações
- listar instrutores
- excluir instrutor

### Pagamentos
- criar pagamento para um aluno
- visualizar pagamento
- registrar pagamento
- verificar pagamentos atrasados
- editar e excluir pagamentos
- listar todos os pagamentos
- listar pagamentos atrasados
- listar pagamentos de um aluno

---

## 📐 Regras de negócio

O sistema segue as seguintes regras:

- todo usuário começa **ativo** ao ser cadastrado
- a autenticação só é aceita se o usuário estiver ativo e o login e a senha estiverem corretos
- todo aluno é vinculado a **exatamente um** instrutor
- uma matrícula nova começa na data do cadastro e vale **1 mês**
- a matrícula está **vigente** enquanto estiver ativa e a data atual não tiver passado da data de fim
- ao renovar uma matrícula vigente, ela ganha mais 1 mês; se já estiver vencida, recomeça a partir da data atual
- o **check-in** só é liberado para alunos ativos e com matrícula vigente
- todo pagamento novo começa como **PENDENTE**
- um pagamento pendente com vencimento já passado passa a ser **ATRASADO**
- ao registrar um pagamento, ele vira **PAGO** e a matrícula do aluno é **renovada**
- é considerado **inadimplente** o aluno que tem pelo menos um pagamento atrasado
- um instrutor **não pode ser excluído** enquanto tiver alunos vinculados
- ao excluir um aluno, os pagamentos dele também são excluídos

---

## 🗂️ Estrutura do projeto

```
src/
└── br/
    └── academia/
        ├── model/
        │   ├── Usuario.java
        │   ├── Aluno.java
        │   ├── Instrutor.java
        │   ├── Pagamento.java
        │   └── StatusPagamento.java
        ├── util/
        └── view/
            └── Menu.java
```

### Organização das classes

**Usuario** — Classe abstrata base do sistema. Reúne os atributos e comportamentos comuns aos usuários: nome, CPF, login, senha e status de ativação. Também mantém a lista geral de usuários cadastrados.

**Aluno** — Especialização de `Usuario` que representa os alunos da academia. Possui: data de nascimento, telefone, e-mail, datas de início e fim da matrícula, valor mensal, status da matrícula e o instrutor responsável.

**Instrutor** — Especialização de `Usuario` que representa os instrutores da academia. Possui: especialidade e indicador de gerente.

**Pagamento** — Representa uma mensalidade de um aluno, contendo: valor, data de vencimento, data de pagamento, status e o aluno ao qual pertence.

**StatusPagamento** — Enumeração com os estados possíveis de um pagamento: `PENDENTE`, `PAGO` e `ATRASADO`.

**Menu** — Classe responsável pela execução principal do sistema.

### Relacionamentos

| Relação | Multiplicidade | Significado |
|---|---|---|
| Aluno → Usuario | herança | Aluno **é um** Usuario |
| Instrutor → Usuario | herança | Instrutor **é um** Usuario |
| Instrutor — Aluno | 1..1 — 0..* | um instrutor pode ter vários alunos; cada aluno tem um instrutor |
| Aluno — Pagamento | 1..1 — 0..* | um aluno pode ter vários pagamentos; cada pagamento é de um aluno |
| Pagamento — StatusPagamento | associação | todo pagamento tem um status |

---

## 💾 Armazenamento de dados

Nesta versão, os dados ficam em **listas em memória** (`ArrayList`) dentro de cada classe. Por isso, as informações existem apenas enquanto o programa está em execução e são perdidas ao encerrá-lo.

A pasta `util/` está reservada para uma futura classe de persistência em arquivos.

---

## 🛠️ Tecnologias e conceitos aplicados

- Java
- Programação Orientada a Objetos
- Herança e classes abstratas
- Encapsulamento (`private`, `protected` e `public`)
- Associação entre classes
- Enumerações (`enum`)
- Métodos estáticos e de instância
- Coleções (`List` e `ArrayList`)
- Datas com `java.time.LocalDate`
- Interface textual via terminal

---

## ▶️ Como executar

### Pré-requisitos
- Java instalado
- JDK configurado no ambiente

### Compilação
No terminal, dentro da raiz do projeto, execute:

```bash
javac -d bin src/br/academia/model/*.java src/br/academia/view/*.java
```

### Execução
```bash
java -cp bin br.academia.view.Menu
```

### Exemplo de fluxo de uso

O `Menu` executa um cenário de demonstração:

1. Cadastra um instrutor gerente
2. Cadastra dois alunos vinculados a esse instrutor
3. Cria um pagamento a vencer e um pagamento já vencido
4. Registra o pagamento do primeiro aluno
5. Lista os pagamentos atrasados e os alunos inadimplentes
6. Lista todos os usuários do sistema
7. Exclui um aluno e mostra o que restou

---

## 👥 Equipe

| Nome | Matrícula |
|---|---|
| *Seu nome* | *Sua matrícula* |

---

## 🎓 Informações acadêmicas

**Disciplina:** *Código — Programação Orientada a Objetos*
**Instituição:** *Nome da instituição — Campus*
**Docente:** *Nome do professor*

---

## 💡 Considerações finais

Este projeto foi desenvolvido com finalidade acadêmica, como exercício prático dos principais fundamentos da Programação Orientada a Objetos aplicados a um cenário real de gestão de academia.

O sistema cobre os requisitos do diagrama de classes proposto e serve como ponto de partida para evoluções futuras, como um menu interativo para o usuário digitar as opções, a persistência dos dados em arquivos, o controle de permissões por perfil de gerente ou a migração para uma interface gráfica ou web. A estrutura orientada a objetos adotada facilita essas expansões sem comprometer a base já construída.

> *"Disciplina no treino, disciplina no código."*

# 📘 Sistema de Avaliação por Disciplinas

Este sistema tem como objetivo gerenciar avaliações acadêmicas por disciplina no contexto de instituições de ensino superior. Ele organiza turmas, permite a criação e aplicação de avaliações por professores e fornece relatórios analíticos sobre o desempenho dos alunos.

---

## 👥 Perfis de Usuário

O sistema é dividido em três perfis principais:

### 🧑‍💼 Administrador

Responsável pelas configurações estruturais e iniciais do sistema:

- Criar turmas com identificação, semestre e ano;
- Cadastrar professores e alunos e vinculá-los às turmas;
- Definir disciplinas associadas às turmas, com carga horária total do semestre;
- O sistema divide automaticamente cada disciplina em dois bimestres.

---

### 👨‍🏫 Professor

Com acesso apenas às turmas e disciplinas sob sua responsabilidade, o professor pode:

- Gerenciar um **banco de questões** por disciplina:
  - **Objetivas**: enunciado, alternativas e gabarito;
  - **Subjetivas**: enunciado e espaço para resposta aberta;
- Criar avaliações em qualquer momento do bimestre, definindo:
  - Questões selecionadas do seu banco;
  - Valor atribuído a cada questão;
  - Tempo disponível para realização da prova;
- Fechar um bimestre, marcando-o como concluído;
- Visualizar relatórios e gráficos:
  - Desempenho da turma por avaliação;
  - Comparativos entre avaliações;
  - Evolução do desempenho por bimestre.

---

### 👨‍🎓 Aluno

Alunos podem:

- Realizar avaliações disponíveis da sua turma;
- Consultar provas realizadas, com correções e notas;
- Acompanhar gráficos de desempenho:
  - Por avaliação;
  - Por bimestre;
  - Evolução ao longo do semestre.

---

## 🧠 Banco de Questões

Cada professor mantém seu próprio banco de questões para cada disciplina:

- Questões **objetivas** (com alternativas e gabarito);
- Questões **subjetivas** (resposta discursiva).

As questões podem ser reutilizadas em avaliações diferentes. O valor atribuído a cada questão é definido no momento da montagem da prova.

---

## 🎯 Objetivos do Sistema

- Oferecer um ambiente prático para a criação, aplicação e análise de avaliações acadêmicas;
- Promover uma gestão eficiente e estruturada de turmas e disciplinas;
- Automatizar a geração de relatórios para professores e alunos;
- Servir como base prática para o estudo de Banco de Dados, com foco em:
  - Modelagem conceitual e relacional;
  - Normalização;
  - Consultas SQL com agregações, joins e subconsultas.

---

## 📊 Relatórios e Gráficos Planejados

O sistema contará com uma série de relatórios gerados a partir das avaliações realizadas, visando fornecer informações relevantes tanto para professores quanto para alunos. Os relatórios utilizarão operações SQL como agregações, junções, ordenações, agrupamentos e subconsultas.

---

### 👨‍🏫 Relatórios para o Professor

1. **Média da Turma por Avaliação**
   - Mostra a média geral da turma em cada avaliação realizada.
   - Gráfico: Barras ou linhas (ex: Avaliação 1, Avaliação 2...).

2. **Comparativo entre Avaliações**
   - Compara o desempenho da turma entre diferentes avaliações de um bimestre.
   - Gráfico: Barras agrupadas (por avaliação e por aluno).

3. **Evolução da Média por Bimestre**
   - Exibe a média da turma no 1º e 2º bimestre da disciplina.
   - Gráfico: Linha ou barra comparativa por bimestre.

4. **Questões com Maior Índice de Erro**
   - Lista as questões mais erradas pelos alunos.
   - Gráfico: Tabela ou barra horizontal com índice de acerto.

---

### 👨‍🎓 Relatórios para o Aluno

1. **Desempenho por Avaliação**
   - Mostra a nota obtida em cada avaliação.
   - Gráfico: Linha de progresso ou radar chart.

2. **Comparação com a Média da Turma**
   - Compara a nota do aluno com a média da turma em uma avaliação.
   - Gráfico: Barras lado a lado.

3. **Evolução por Bimestre**
   - Mostra a média do aluno no 1º e 2º bimestre.
   - Gráfico: Linha ou barras comparativas.

---

### 🧠 Considerações Técnicas

- Todos os relatórios serão implementados com base em consultas SQL diretamente no PostgreSQL.
- As consultas farão uso de:
  - `JOIN` entre alunos, respostas, avaliações e questões;
  - `GROUP BY` e funções como `AVG`, `COUNT`, `SUM`;
  - Subconsultas para calcular rankings e comparações;
  - Ordenações para apresentar resultados relevantes.
INSERT INTO USUARIO (Nome, Email, Senha) VALUES
('Admin User', 'admin@example.com', 'senha_hash_admin'), 
('Professora Ada', 'ada@example.com', 'senha_hash_ada'),   
('Professor Alan', 'alan@example.com', 'senha_hash_alan'), 
('Alice Aluna', 'alice@example.com', 'senha_hash_alice'), 
('Bob Aluno', 'bob@example.com', 'senha_hash_bob'),       
('Charles Aluno', 'charles@example.com', 'senha_hash_charles'), 
('David Aluno', 'david@example.com', 'senha_hash_david');     


INSERT INTO ADMINISTRADOR (ID_Usuario) VALUES (1);


INSERT INTO PROFESSOR (ID_Usuario) VALUES (2), (3);


INSERT INTO ALUNO (ID_Usuario, Matricula) VALUES
(4, 'MAT001'),
(5, 'MAT002'),
(6, 'SCI001'),
(7, 'SCI002');


INSERT INTO DISCIPLINA (Nome_Disciplina, Descricao, Qtd_Horas_Semestre_Padrao) VALUES
('Matemática Discreta', 'Conceitos básicos de matemática discreta.', 60), 
('Introdução à Ciência de Dados', 'Fundamentos da ciência de dados.', 75); 


INSERT INTO TURMA (Nome_Turma, Ano_Semestre, ID_Disciplina, ID_Professor_Responsavel) VALUES
('MD-2025-1-A', '2025/1', 1, 2); 

INSERT INTO TURMA (Nome_Turma, Ano_Semestre, ID_Disciplina, ID_Professor_Responsavel) VALUES
('ICD-2025-1-B', '2025/1', 2, 3); 


INSERT INTO INSCRICAO_ALUNO_TURMA (ID_Aluno, ID_Turma, Data_Inscricao) VALUES
(4, 1, '2025-01-10'),
(5, 1, '2025-01-11');

INSERT INTO INSCRICAO_ALUNO_TURMA (ID_Aluno, ID_Turma, Data_Inscricao) VALUES
(6, 2, '2025-01-12'),
(7, 2, '2025-01-13');



INSERT INTO BIMESTRE (ID_Turma, Numero_Bimestre, Data_Inicio, Data_Fim, Status) VALUES
(1, 1, '2025-02-01', '2025-04-15', 'Fechado'), 
(1, 2, '2025-04-16', '2025-06-30', 'Aberto');  

INSERT INTO BIMESTRE (ID_Turma, Numero_Bimestre, Data_Inicio, Data_Fim, Status) VALUES
(2, 1, '2025-02-01', '2025-04-15', 'Fechado'), 
(2, 2, '2025-04-16', '2025-06-30', 'Aberto'); 


INSERT INTO QUESTAO (Enunciado, Tipo_Questao, ID_Professor_Criador, Gabarito_Descritivo) VALUES
('Qual o valor de 2+2?', 'Objetiva', 2, 'A resposta correta é 4.'), 
('Explique o Princípio da Casa dos Pombos.', 'Subjetiva', 2, 'Se n pombos ocupam m casas e n > m, então pelo menos uma casa é ocupada por mais de um pombo.'); 

INSERT INTO QUESTAO (Enunciado, Tipo_Questao, ID_Professor_Criador, Gabarito_Descritivo) VALUES
('O que é Overfitting em Machine Learning?', 'Objetiva', 3, 'Modelo se ajusta demais aos dados de treino, perdendo capacidade de generalização.'), 
('Descreva o processo de ETL em um contexto de Business Intelligence.', 'Subjetiva', 3, 'Extract, Transform, Load - processo de integração de dados de múltiplas fontes para um destino consolidado.'); -- ID_Questao = 4


INSERT INTO OPCAO_QUESTAO (ID_Questao, Texto_Opcao, Correta) VALUES
(1, '3', FALSE), (1, '4', TRUE), (1, '5', FALSE); 

INSERT INTO OPCAO_QUESTAO (ID_Questao, Texto_Opcao, Correta) VALUES
(3, 'Um modelo que é muito simples para capturar a complexidade dos dados.', FALSE), 
(3, 'Um modelo que aprende os dados de treinamento tão bem que performa mal em dados novos e não vistos.', TRUE), 
(3, 'Um modelo treinado com uma quantidade insuficiente de dados.', FALSE); 


INSERT INTO AVALIACAO (ID_Bimestre, ID_Professor_Aplicador, Titulo, Data_Hora_Disponibilizacao, Tempo_Disponivel_Minutos) VALUES
(1, 2, 'Prova 1 - Matemática Discreta - Bimestre 1', '2025-03-10 08:00:00', 90); 

INSERT INTO AVALIACAO (ID_Bimestre, ID_Professor_Aplicador, Titulo, Data_Hora_Disponibilizacao, Tempo_Disponivel_Minutos) VALUES
(3, 3, 'Prova 1 - Ciência de Dados - Bimestre 1', '2025-03-12 08:00:00', 100); 


INSERT INTO AVALIACAO_QUESTAO (ID_Avaliacao, ID_Questao, Valor_Questao) VALUES
(1, 1, 5.0),
(1, 2, 5.0);

INSERT INTO AVALIACAO_QUESTAO (ID_Avaliacao, ID_Questao, Valor_Questao) VALUES
(2, 3, 4.0),
(2, 4, 6.0);




INSERT INTO REALIZACAO_AVALIACAO (ID_Avaliacao, ID_Aluno, Data_Hora_Inicio, Data_Hora_Fim, Status_Realizacao, Nota_Obtida_Total) VALUES
(1, 4, '2025-03-10 08:05:00', '2025-03-10 09:15:00', 'Corrigida', 8.5); 

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, ID_Opcao_Escolhida, Nota_Atribuida_Questao) VALUES (1, 1, 2, 5.0);

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, Texto_Resposta, Nota_Atribuida_Questao) VALUES (1, 2, 'É quando tem mais pombos que casas e alguns pombos ficam sem casa ou dividem.', 3.5);

INSERT INTO REALIZACAO_AVALIACAO (ID_Avaliacao, ID_Aluno, Data_Hora_Inicio, Data_Hora_Fim, Status_Realizacao, Nota_Obtida_Total) VALUES
(1, 5, '2025-03-10 08:02:00', '2025-03-10 09:00:00', 'Corrigida', 5.0); 

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, ID_Opcao_Escolhida, Nota_Atribuida_Questao) VALUES (2, 1, 1, 0.0);

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, Texto_Resposta, Nota_Atribuida_Questao) VALUES (2, 2, 'Se n itens são postos em m recipientes, com n > m, então pelo menos um recipiente contém mais de um item. É um princípio fundamental da combinatória.', 5.0);


INSERT INTO REALIZACAO_AVALIACAO (ID_Avaliacao, ID_Aluno, Data_Hora_Inicio, Data_Hora_Fim, Status_Realizacao, Nota_Obtida_Total) VALUES
(2, 6, '2025-03-12 08:10:00', '2025-03-12 09:30:00', 'Corrigida', 10.0); 

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, ID_Opcao_Escolhida, Nota_Atribuida_Questao) VALUES (3, 3, 5, 4.0);

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, Texto_Resposta, Nota_Atribuida_Questao) VALUES (3, 4, 'Extract, Transform, Load é um processo para mover dados de múltiplas fontes, reformatá-los e carregá-los em um data warehouse ou outro destino unificado para análise.', 6.0);


INSERT INTO REALIZACAO_AVALIACAO (ID_Avaliacao, ID_Aluno, Data_Hora_Inicio, Data_Hora_Fim, Status_Realizacao, Nota_Obtida_Total) VALUES
(2, 7, '2025-03-12 08:05:00', '2025-03-12 09:35:00', 'Corrigida', 3.0); 

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, ID_Opcao_Escolhida, Nota_Atribuida_Questao) VALUES (4, 3, 4, 0.0);

INSERT INTO RESPOSTA_ALUNO (ID_Realizacao, ID_Questao, Texto_Resposta, Nota_Atribuida_Questao) VALUES (4, 4, 'É sobre carregar dados de um lugar para outro.', 3.0);
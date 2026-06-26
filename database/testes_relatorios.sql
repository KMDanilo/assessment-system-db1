

-- Mostra a média geral da turma em cada avaliação realizada.
SELECT
    T.Nome_Turma,
    A.ID_Avaliacao,
    A.Titulo AS Titulo_Avaliacao,
    ROUND(AVG(RA.Nota_Obtida_Total), 2) AS Media_Turma_Nesta_Avaliacao
FROM AVALIACAO A
JOIN BIMESTRE B ON A.ID_Bimestre = B.ID_Bimestre
JOIN TURMA T ON B.ID_Turma = T.ID_Turma
JOIN REALIZACAO_AVALIACAO RA ON A.ID_Avaliacao = RA.ID_Avaliacao
WHERE T.ID_Turma = 1 
GROUP BY T.Nome_Turma, A.ID_Avaliacao, A.Titulo
ORDER BY A.ID_Avaliacao;


-- Compara o desempenho da turma (notas dos alunos) entre diferentes avaliações de um bimestre.
SELECT
    U.Nome AS Nome_Aluno,
    A.ID_Avaliacao,
    A.Titulo AS Titulo_Avaliacao,
    RA.Nota_Obtida_Total AS Nota_Aluno_Na_Avaliacao
FROM REALIZACAO_AVALIACAO RA
JOIN ALUNO AL ON RA.ID_Aluno = AL.ID_Usuario
JOIN USUARIO U ON AL.ID_Usuario = U.ID_Usuario
JOIN AVALIACAO A ON RA.ID_Avaliacao = A.ID_Avaliacao
JOIN BIMESTRE B ON A.ID_Bimestre = B.ID_Bimestre
WHERE B.ID_Turma = 1 AND B.Numero_Bimestre = 1 
ORDER BY U.Nome, A.ID_Avaliacao;


-- Exibe a média da turma no 1º e 2º bimestre da disciplina.
SELECT
    T.Nome_Turma,
    B.Numero_Bimestre,
    ROUND(AVG(RA.Nota_Obtida_Total), 2) AS Media_Turma_No_Bimestre
FROM REALIZACAO_AVALIACAO RA
JOIN AVALIACAO A ON RA.ID_Avaliacao = A.ID_Avaliacao
JOIN BIMESTRE B ON A.ID_Bimestre = B.ID_Bimestre
JOIN TURMA T ON B.ID_Turma = T.ID_Turma
WHERE T.ID_Turma = 1 
GROUP BY T.Nome_Turma, B.Numero_Bimestre
ORDER BY B.Numero_Bimestre;

-- Lista as questões mais erradas pelos alunos em uma avaliação específica.
SELECT
    Q.ID_Questao,
    SUBSTRING(Q.Enunciado FROM 1 FOR 50) || '...' AS Enunciado_Curto, 
    AQ.Valor_Questao,
    COUNT(RAS.ID_Realizacao) AS Total_Respostas_Para_Questao,
    SUM(CASE WHEN RAS.Nota_Atribuida_Questao < AQ.Valor_Questao THEN 1 ELSE 0 END) AS Quantidade_De_Erros_Parciais_Ou_Totais,
    ROUND((SUM(CASE WHEN RAS.Nota_Atribuida_Questao < AQ.Valor_Questao THEN 1 ELSE 0 END) * 100.0 / COUNT(RAS.ID_Realizacao)), 2) AS Percentual_De_Erro
FROM QUESTAO Q
JOIN AVALIACAO_QUESTAO AQ ON Q.ID_Questao = AQ.ID_Questao
JOIN RESPOSTA_ALUNO RAS ON Q.ID_Questao = RAS.ID_Questao
JOIN REALIZACAO_AVALIACAO RA ON RAS.ID_Realizacao = RA.ID_Realizacao AND RA.ID_Avaliacao = AQ.ID_Avaliacao
WHERE AQ.ID_Avaliacao = 1
GROUP BY Q.ID_Questao, Q.Enunciado, AQ.Valor_Questao
HAVING COUNT(RAS.ID_Realizacao) > 0 
ORDER BY Percentual_De_Erro DESC, Quantidade_De_Erros_Parciais_Ou_Totais DESC;



-- Mostra a nota obtida em cada avaliação.
SELECT
    A.ID_Avaliacao,
    A.Titulo AS Titulo_Avaliacao,
    RA.Nota_Obtida_Total AS Minha_Nota
FROM REALIZACAO_AVALIACAO RA
JOIN AVALIACAO A ON RA.ID_Avaliacao = A.ID_Avaliacao
WHERE RA.ID_Aluno = 4 
ORDER BY A.Data_Hora_Disponibilizacao;

-- Compara a nota do aluno com a média da turma em uma avaliação.
WITH MediaTurmaAvaliacao AS (
    SELECT
        RA.ID_Avaliacao,
        ROUND(AVG(RA.Nota_Obtida_Total), 2) AS Media_Geral_Turma_Nesta_Avaliacao
    FROM REALIZACAO_AVALIACAO RA
    WHERE RA.ID_Avaliacao = 1 
    GROUP BY RA.ID_Avaliacao
)
SELECT
    U.Nome AS Nome_Aluno,
    A.Titulo AS Titulo_Avaliacao,
    RA.Nota_Obtida_Total AS Minha_Nota,
    MTA.Media_Geral_Turma_Nesta_Avaliacao
FROM REALIZACAO_AVALIACAO RA
JOIN ALUNO AL ON RA.ID_Aluno = AL.ID_Usuario
JOIN USUARIO U ON AL.ID_Usuario = U.ID_Usuario
JOIN AVALIACAO A ON RA.ID_Avaliacao = A.ID_Avaliacao
JOIN MediaTurmaAvaliacao MTA ON RA.ID_Avaliacao = MTA.ID_Avaliacao
WHERE RA.ID_Aluno = 4 AND RA.ID_Avaliacao = 1; 


-- Mostra a média do aluno no 1º e 2º bimestre.
SELECT
    U.Nome AS Nome_Aluno,
    T.Nome_Turma,
    B.Numero_Bimestre,
    ROUND(AVG(RA.Nota_Obtida_Total), 2) AS Minha_Media_No_Bimestre
FROM REALIZACAO_AVALIACAO RA
JOIN ALUNO AL ON RA.ID_Aluno = AL.ID_Usuario
JOIN USUARIO U ON AL.ID_Usuario = U.ID_Usuario
JOIN AVALIACAO A ON RA.ID_Avaliacao = A.ID_Avaliacao
JOIN BIMESTRE B ON A.ID_Bimestre = B.ID_Bimestre
JOIN TURMA T ON B.ID_Turma = T.ID_Turma
WHERE RA.ID_Aluno = 4 AND B.ID_Turma = 1 
GROUP BY U.Nome, T.Nome_Turma, B.Numero_Bimestre
ORDER BY B.Numero_Bimestre;
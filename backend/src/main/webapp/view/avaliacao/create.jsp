<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Nova Avaliação</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Nova Avaliação</h1><hr>

    <form action="${pageContext.request.contextPath}/avaliacao/create" method="post">
        <h4>1. Informações Gerais</h4>
        <div class="form-group">
            <label for="titulo">Título da Avaliação</label>
            <input type="text" class="form-control" id="titulo" name="titulo" required>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label for="idBimestre">Bimestre</label>
                    <select class="form-control" id="idBimestre" name="idBimestre" required>
                        <option value="" disabled selected>Selecione...</option>
                        <c:forEach var="bimestre" items="${bimestreList}">
                            <option value="${bimestre.idBimestre}">
                                    ${bimestre.turma.nomeTurma} - ${bimestre.numeroBimestre}º Bimestre
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label for="idProfessor">Professor Aplicador</label>
                    <select class="form-control" id="idProfessor" name="idProfessor" required>
                        <option value="" disabled selected>Selecione...</option>
                        <c:forEach var="prof" items="${professorList}">
                            <option value="${prof.idUsuario}">${prof.nome}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
        </div>
        <div class="row" style="margin-top: 15px;">
            <div class="col-md-6">
                <div class="form-group">
                    <label for="dataHoraDisponibilizacao">Data e Hora de Disponibilização</label>
                    <input type="datetime-local" class="form-control" id="dataHoraDisponibilizacao" name="dataHoraDisponibilizacao" required>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label for="tempoDisponivel">Tempo Disponível (minutos)</label>
                    <input type="number" class="form-control" id="tempoDisponivel" name="tempoDisponivel" min="1" required>
                </div>
            </div>
        </div>

        <hr>
        <h4>2. Seleção de Questões</h4>
        <p>Selecione as questões que farão parte desta avaliação e defina o valor de cada uma.</p>

        <table class="table table-condensed">
            <thead>
            <tr>
                <th>Incluir?</th>
                <th>ID</th>
                <th>Enunciado</th>
                <th>Tipo</th>
                <th>Valor da Questão</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="q" items="${questoesDoProfessor}">
                <tr>
                    <td>
                        <input type="checkbox" name="questoes" value="${q.idQuestao}">
                    </td>
                    <td>${q.idQuestao}</td>
                    <td><c:out value="${q.enunciado}"/></td>
                    <td>${q.tipoQuestao}</td>
                    <td>
                        <input type="number" step="0.01" min="0" class="form-control" style="width: 100px;"
                               name="valorQuestao_${q.idQuestao}" placeholder="Ex: 2.5">
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <hr>
        <button type="submit" class="btn btn-success">Criar Avaliação</button>
        <a href="${pageContext.request.contextPath}/avaliacao" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
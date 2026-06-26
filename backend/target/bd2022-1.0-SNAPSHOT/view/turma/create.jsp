<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Nova Turma</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Nova Turma</h1><hr>
    <form action="${pageContext.request.contextPath}/turma" method="post">
        <div class="form-group">
            <label for="nomeTurma">Nome da Turma (ex: TADS-2025-1A)</label>
            <input type="text" class="form-control" id="nomeTurma" name="nomeTurma" required>
        </div>
        <div class="form-group">
            <label for="anoSemestre">Ano/Semestre (ex: 2025/1)</label>
            <input type="text" class="form-control" id="anoSemestre" name="anoSemestre" required>
        </div>
        <div class="form-group">
            <label for="idDisciplina">Disciplina</label>
            <select class="form-control" id="idDisciplina" name="idDisciplina" required>
                <option value="">-- Selecione uma Disciplina --</option>
                <c:forEach var="disciplina" items="${disciplinaList}">
                    <option value="${disciplina.idDisciplina}">${disciplina.nomeDisciplina}</option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="idProfessor">Professor Responsável</label>
            <select class="form-control" id="idProfessor" name="idProfessor" required>
                <option value="">-- Selecione um Professor --</option>
                <c:forEach var="professor" items="${professorList}">
                    <option value="${professor.idUsuario}">${professor.nome}</option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-success">Salvar</button>
        <a href="${pageContext.request.contextPath}/turma" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
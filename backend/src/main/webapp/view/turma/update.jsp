<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Editar Turma</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Editar Turma</h1><hr>
    <form action="${pageContext.request.contextPath}/turma" method="post">
        <input type="hidden" name="id" value="${turma.idTurma}">
        <div class="form-group">
            <label for="nomeTurma">Nome da Turma</label>
            <input type="text" class="form-control" id="nomeTurma" name="nomeTurma" value="${turma.nomeTurma}" required>
        </div>
        <div class="form-group">
            <label for="anoSemestre">Ano/Semestre</label>
            <input type="text" class="form-control" id="anoSemestre" name="anoSemestre" value="${turma.anoSemestre}" required>
        </div>
        <div class="form-group">
            <label for="idDisciplina">Disciplina</label>
            <select class="form-control" id="idDisciplina" name="idDisciplina" required>
                <c:forEach var="disciplina" items="${disciplinaList}">
                    <option value="${disciplina.idDisciplina}" ${disciplina.idDisciplina == turma.disciplina.idDisciplina ? 'selected' : ''}>
                            ${disciplina.nomeDisciplina}
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="idProfessor">Professor Responsável</label>
            <select class="form-control" id="idProfessor" name="idProfessor" required>
                <c:forEach var="professor" items="${professorList}">
                    <option value="${professor.idUsuario}" ${professor.idUsuario == turma.professorResponsavel.idUsuario ? 'selected' : ''}>
                            ${professor.nome}
                    </option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Atualizar</button>
        <a href="${pageContext.request.contextPath}/turma" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
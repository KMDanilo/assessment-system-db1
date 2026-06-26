<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Gerenciamento de Turmas</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Gerenciamento de Turmas</h1><hr>
  <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
  <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>
  <a href="${pageContext.request.contextPath}/turma/create" class="btn btn-success">Nova Turma</a> <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar</a></p>
  <table class="table table-striped">
    <thead><tr><th>ID</th><th>Nome da Turma</th><th>Ano/Semestre</th><th>Disciplina</th><th>Professor Responsável</th><th>Ações</th></tr></thead>
    <tbody>
    <c:forEach var="turma" items="${turmaList}">
      <tr>
        <td>${turma.idTurma}</td>
        <td>${turma.nomeTurma}</td>
        <td>${turma.anoSemestre}</td>
        <td>${turma.disciplina.nomeDisciplina}</td>
        <td>${turma.professorResponsavel.nome}</td>
        <td>
          <a href="${pageContext.request.contextPath}/turma/update?id=${turma.idTurma}" class="btn btn-primary btn-sm">Editar</a>
          <a href="${pageContext.request.contextPath}/turma/details?id=${turma.idTurma}" class="btn btn-info btn-sm">Inscrições</a>
          <a href="${pageContext.request.contextPath}/turma/delete?id=${turma.idTurma}" class="btn btn-danger btn-sm" onclick="return confirm('Tem certeza?');">Excluir</a>
        </td>
      </tr>
    </c:forEach>
    </tbody>
  </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
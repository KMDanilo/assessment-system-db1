<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Selecionar Turma para Relatório</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Relatório de Média de Notas</h1>
  <p>Selecione a turma para a qual você deseja gerar o relatório.</p>
  <hr>

  <div class="list-group">
    <c:forEach var="turma" items="${turmaList}">
      <a href="${pageContext.request.contextPath}/turma/relatorio?id_turma=${turma.idTurma}&tipo=${tipoRelatorio}" class="list-group-item list-group-item-action">
        <c:out value="${turma.nomeTurma}"/> (<c:out value="${turma.anoSemestre}"/>)
      </a>
    </c:forEach>
  </div>

  <hr>
  <a href="${pageContext.request.contextPath}/relatorios" class="btn btn-default">Voltar</a>
</div>
<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
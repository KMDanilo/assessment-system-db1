<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <title>Central de Relatórios</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Central de Relatórios</h1>
  <p>Selecione um relatório para visualizar.</p>
  <hr>

  <div class="list-group">
    <a href="${pageContext.request.contextPath}/relatorios/selecionar-turma?tipo=medias" class="list-group-item list-group-item-action">
      <strong>Relatório 1:</strong> Média de Notas por Avaliação de uma Turma
    </a>
    <a href="${pageContext.request.contextPath}/relatorios/selecionar-turma?tipo=distribuicao" class="list-group-item list-group-item-action">
      <strong>Relatório 2:</strong> Comparativo de Desempenho entre Avaliações
    </a>
    <a href="${pageContext.request.contextPath}/relatorios/selecionar-turma?tipo=evolucao" class="list-group-item list-group-item-action">
      <strong>Relatório 3:</strong> Evolução do Desempenho por Bimestre
    </a>
  </div>

  <hr>
  <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a>
</div>
<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
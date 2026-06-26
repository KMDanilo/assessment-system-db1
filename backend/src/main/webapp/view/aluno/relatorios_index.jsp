<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Meu Desempenho</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Meu Desempenho</h1>
    <p>Selecione um relatório para visualizar sua evolução.</p>
    <hr>

    <div class="list-group">
        <a href="${pageContext.request.contextPath}/aluno/relatorios/notas-por-avaliacao" class="list-group-item list-group-item-action">
            <strong>Relatório 1:</strong> Minhas Notas por Avaliação
        </a>
        <a href="${pageContext.request.contextPath}/aluno/relatorios/media-por-bimestre" class="list-group-item list-group-item-action">
            <strong>Relatório 2:</strong> Minha Média por Bimestre
        </a>
    </div>

    <hr>
    <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a>
</div>
<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
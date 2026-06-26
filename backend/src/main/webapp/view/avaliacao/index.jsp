<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Gerenciamento de Avaliações</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Gerenciamento de Avaliações</h1><hr>

    <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
    <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

    <p>
        <a href="${pageContext.request.contextPath}/avaliacao/create" class="btn btn-success">Nova Avaliação</a>
        <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a>
    </p>

    <table class="table table-striped">
        <thead>
        <tr>
            <th>ID</th>
            <th>Título</th>
            <th>Turma</th>
            <th>Bimestre</th>
            <th>Data de Disponibilização</th>
            <th>Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="avaliacao" items="${avaliacaoList}">
            <tr>
                <td>${avaliacao.idAvaliacao}</td>
                <td><c:out value="${avaliacao.titulo}"/></td>
                <td><c:out value="${avaliacao.bimestre.turma.nomeTurma}"/></td>
                <td><c:out value="${avaliacao.bimestre.numeroBimestre}"/>º</td>
                <td>${avaliacao.dataHoraDisponibilizacao}</td>
                <td>
                    <a href="${pageContext.request.contextPath}/avaliacao/update?id=${avaliacao.idAvaliacao}" class="btn btn-primary btn-sm">Editar</a>


                    <a href="${pageContext.request.contextPath}/avaliacao/submissoes?id_avaliacao=${avaliacao.idAvaliacao}" class="btn btn-info btn-sm">Corrigir</a>

                    <a href="${pageContext.request.contextPath}/avaliacao/delete?id=${avaliacao.idAvaliacao}"
                       class="btn btn-danger btn-sm"
                       onclick="return confirm('Tem certeza? A exclusão não pode ser desfeita.');">Excluir</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp" %>
    <title>Acadêmico: Disciplinas</title>
</head>
<body>
<div class="container">
    <h1>Gerenciamento de Disciplinas</h1>
    <hr>

    <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
    <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

    <p>
        <a href="${pageContext.request.contextPath}/disciplina/create" class="btn btn-success">Nova Disciplina</a>
        <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar</a>
    </p>

    <table class="table table-striped table-hover">
        <thead>
        <tr>
            <th>ID</th>
            <th>Nome da Disciplina</th>
            <th>Carga Horária</th>
            <th>Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="disciplina" items="${disciplinaList}">
            <tr>
                <td>${disciplina.idDisciplina}</td>
                <td>${disciplina.nomeDisciplina}</td>
                <td>${disciplina.qtdHorasSemestrePadrao}h</td>
                <td>
                    <a href="${pageContext.request.contextPath}/disciplina/update?id=${disciplina.idDisciplina}" class="btn btn-primary btn-sm">Editar</a>
                    <a href="${pageContext.request.contextPath}/disciplina/delete?id=${disciplina.idDisciplina}" class="btn btn-danger btn-sm" onclick="return confirm('Tem certeza que deseja excluir esta disciplina?');">Excluir</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
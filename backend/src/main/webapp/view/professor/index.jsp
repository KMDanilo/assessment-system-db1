<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Gerenciamento de Professores</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Gerenciamento de Professores</h1><hr>
    <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
    <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

    <p><a href="${pageContext.request.contextPath}/professor/create" class="btn btn-success">Novo Professor</a> <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar</a></p>

    <table class="table table-striped">
        <thead><tr><th>ID</th><th>Nome</th><th>Email</th><th>Ações</th></tr></thead>
        <tbody>
        <c:forEach var="professor" items="${professorList}">
            <tr>
                <td>${professor.idUsuario}</td>
                <td>${professor.nome}</td>
                <td>${professor.email}</td>
                <td>
                    <a href="${pageContext.request.contextPath}/professor/update?id=${professor.idUsuario}" class="btn btn-primary btn-sm">Editar</a>
                    <a href="${pageContext.request.contextPath}/professor/delete?id=${professor.idUsuario}" class="btn btn-danger btn-sm" onclick="return confirm('Tem certeza?');">Excluir</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
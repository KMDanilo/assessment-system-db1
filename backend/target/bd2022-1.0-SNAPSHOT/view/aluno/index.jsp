<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Gerenciamento de Alunos</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Gerenciamento de Alunos</h1><hr>
    <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
    <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

    <p><a href="${pageContext.request.contextPath}/aluno/create" class="btn btn-success">Novo Aluno</a> <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar</a></p>

    <table class="table table-striped">
        <thead>
        <tr>
            <th>ID</th>
            <th>Matrícula</th>
            <th>Nome</th>
            <th>Email</th>
            <th>Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="aluno" items="${alunoList}">
            <tr>
                <td>${aluno.idUsuario}</td>
                <td>${aluno.matricula}</td>
                <td>${aluno.nome}</td>
                <td>${aluno.email}</td>
                <td>

                    <a href="${pageContext.request.contextPath}/aluno/update?id=${aluno.idUsuario}" class="btn btn-primary btn-sm">Editar</a>
                    <a href="${pageContext.request.contextPath}/aluno/delete?id=${aluno.idUsuario}" class="btn btn-danger btn-sm" onclick="return confirm('Tem certeza?');">Excluir</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
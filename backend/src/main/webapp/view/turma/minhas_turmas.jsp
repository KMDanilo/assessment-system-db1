<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Minhas Turmas</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Minhas Turmas</h1>
    <p>Aqui estão todas as turmas em que você está inscrito.</p>
    <hr>
    <p><a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a></p>

    <c:if test="${empty minhasTurmasList}">
        <div class="alert alert-info">Você não está inscrito em nenhuma turma no momento.</div>
    </c:if>

    <c:if test="${not empty minhasTurmasList}">
        <div class="list-group">
            <c:forEach var="turma" items="${minhasTurmasList}">
                <div class="list-group-item">
                    <h4 class="list-group-item-heading">${turma.disciplina.nomeDisciplina} - Turma: ${turma.nomeTurma}</h4>
                    <p class="list-group-item-text">
                        <strong>Descrição:</strong> <c:out value="${turma.disciplina.descricao}"/>
                    </p>
                    <ul class="list-unstyled" style="margin-top: 10px; font-size: 14px;">
                        <li><strong>Professor(a):</strong> <c:out value="${turma.professorResponsavel.nome}"/></li>
                        <li><strong>Período:</strong> <c:out value="${turma.anoSemestre}"/></li>
                    </ul>
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
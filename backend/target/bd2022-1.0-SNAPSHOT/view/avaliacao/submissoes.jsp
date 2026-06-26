<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <title>Submissões da Avaliação</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Submissões para a Avaliação</h1>
    <h3><c:out value="${avaliacao.titulo}"/></h3>
    <hr>

    <p>
        <a href="${pageContext.request.contextPath}/avaliacao" class="btn btn-default">
            <i class="fa fa-arrow-left"></i> Voltar para Avaliações
        </a>
    </p>

    <table class="table table-striped table-hover">
        <thead>
        <tr>
            <th>Aluno</th>
            <th>Status da Realização</th>
            <th>Início</th>
            <th>Fim</th>
            <th>Nota Obtida</th>
            <th>Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:choose>
            <c:when test="${not empty submissoesList}">
                <c:forEach var="submissao" items="${submissoesList}">
                    <tr>
                        <td><c:out value="${submissao.aluno.nome}"/></td>
                        <td><c:out value="${submissao.statusRealizacao.descricao}"/></td>


                        <td><c:out value="${submissao.dataHoraInicio}"/></td>
                        <td><c:out value="${submissao.dataHoraFim}"/></td>


                        <td>
                            <c:if test="${not empty submissao.notaObtidaTotal}">
                                <fmt:formatNumber value="${submissao.notaObtidaTotal}" minFractionDigits="2" maxFractionDigits="2"/>
                            </c:if>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/prova/corrigir?id_realizacao=${submissao.idRealizacao}"
                               class="btn btn-primary btn-sm">
                                Corrigir Prova
                            </a>
                        </td>
                    </tr>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <tr>
                    <td colspan="6">Nenhum aluno realizou esta avaliação ainda.</td>
                </tr>
            </c:otherwise>
        </c:choose>
        </tbody>
    </table>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
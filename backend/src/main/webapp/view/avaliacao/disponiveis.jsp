<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Avaliações Disponíveis</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Avaliações Disponíveis</h1>
    <p>Aqui estão todas as avaliações que você pode realizar.</p>
    <hr>
    <p><a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a></p>

    <c:if test="${empty avaliacoesDisponiveis}">
        <div class="alert alert-info">Não há nenhuma avaliação disponível para você no momento.</div>
    </c:if>

    <c:if test="${not empty avaliacoesDisponiveis}">
        <div class="list-group">
            <c:forEach var="realizacao" items="${avaliacoesDisponiveis}">
                <div class="list-group-item">
                    <h4 class="list-group-item-heading">${realizacao.avaliacao.titulo}</h4>
                    <p class="list-group-item-text">
                        <strong>Duração:</strong> ${realizacao.avaliacao.tempoDisponivelMinutos} minutos <br>
                        <strong>Status:</strong> <span class="label label-default">${realizacao.statusRealizacao.getDescricao()}</span>
                    </p>
                    <br>

                    <c:choose>
                        <c:when test="${realizacao.statusRealizacao.name() == 'NAO_INICIADA'}">
                            <a href="${pageContext.request.contextPath}/prova/iniciar?idRealizacao=${realizacao.idRealizacao}" class="btn btn-success">
                                Iniciar Prova
                            </a>
                            </a>
                        </c:when>
                        <c:when test="${realizacao.statusRealizacao.name() == 'EM_ANDAMENTO'}">
                            <a href="${pageContext.request.contextPath}/prova/iniciar?idRealizacao=${realizacao.idRealizacao}" class="btn btn-warning">
                                Continuar Prova
                            </a>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-default" disabled>Prova Finalizada</button>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Minhas Avaliações</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Minhas Avaliações</h1>
  <p>Aqui estão todas as avaliações disponíveis para você.</p>
  <hr>
  <p><a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a></p>

  <c:if test="${empty avaliacoesDisponiveis}">
    <div class="alert alert-info">Não há nenhuma avaliação disponível para você no momento.</div>
  </c:if>

  <c:if test="${not empty avaliacoesDisponiveis}">
    <div class="list-group">
      <c:forEach var="realizacao" items="${avaliacoesDisponiveis}">
        <a href="${pageContext.request.contextPath}/aluno/provas?idRealizacao=${realizacao.idRealizacao}" class="list-group-item">
          <h4 class="list-group-item-heading">${realizacao.avaliacao.titulo}</h4>
          <p class="list-group-item-text">
            Duração: ${realizacao.avaliacao.tempoDisponivelMinutos} minutos
          </p>
          <c:choose>
            <c:when test="${realizacao.statusRealizacao.name() == 'NAO_INICIADA'}">
              <span class="label label-success">Iniciar Prova</span>
            </c:when>
            <c:when test="${realizacao.statusRealizacao.name() == 'EM_ANDAMENTO'}">
              <span class="label label-warning">Continuar Prova</span>
            </c:when>
            <c:otherwise>
              <span class="label label-default">Prova Finalizada</span>
            </c:otherwise>
          </c:choose>
        </a>
      </c:forEach>
    </div>
  </c:if>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
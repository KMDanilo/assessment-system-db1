<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:useBean id="avaliacoesRealizadas" scope="request" type="java.util.List<model.RealizacaoAvaliacao>"/>

<c:set var="title" value="Minhas Notas" scope="request"/>
<jsp:include page="/view/include/head.jsp"/>

<div class="container">
  <h2>Minhas Notas</h2>
  <hr>

  <c:if test="${not empty avaliacoesRealizadas}">
    <table class="table table-striped table-hover">
      <thead>
      <tr>
        <th>Avaliação</th>
        <th>Data de Realização</th>
        <th>Status</th>
        <th>Nota</th>
      </tr>
      </thead>
      <tbody>
      <c:forEach items="${avaliacoesRealizadas}" var="realizacao">
        <tr>
          <td>${realizacao.avaliacao.titulo}</td>
          <td>
            <c:if test="${not empty realizacao.dataHoraFim}">
              <fmt:formatDate value="${realizacao.getDataHoraFimAsDate()}" pattern="dd/MM/yyyy HH:mm"/>
            </c:if>
          </td>
          <td>
            <c:choose>
              <c:when test="${realizacao.statusRealizacao.name() == 'CORRIGIDA'}">
                <span class="label label-success">${realizacao.statusRealizacao.descricao}</span>
              </c:when>
              <c:when test="${realizacao.statusRealizacao.name() == 'CONCLUIDA'}">
                <span class="label label-warning">Aguardando Correção</span>
              </c:when>
              <c:otherwise>
                <span class="label label-default">${realizacao.statusRealizacao.descricao}</span>
              </c:otherwise>
            </c:choose>
          </td>
          <td>
            <c:choose>
              <c:when test="${realizacao.statusRealizacao.name() == 'CORRIGIDA' and not empty realizacao.notaObtidaTotal}">
                <strong><fmt:formatNumber value="${realizacao.notaObtidaTotal}" type="number" minFractionDigits="2" maxFractionDigits="2"/></strong>
              </c:when>
              <c:otherwise>
                -
              </c:otherwise>
            </c:choose>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </c:if>
  <c:if test="${empty avaliacoesRealizadas}">
    <div class="alert alert-info">
      Nenhuma avaliação concluída para exibir as notas.
    </div>
  </c:if>
</div>

<%@include file="/view/include/scripts.jsp"%>
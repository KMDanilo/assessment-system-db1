<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<jsp:useBean id="turmasDoAluno" scope="request" type="java.util.List<model.Turma>"/>

<c:set var="title" value="Minhas Turmas" scope="request"/>
<jsp:include page="/view/include/head.jsp"/>

<div class="container">
  <h2>Minhas Turmas</h2>
  <hr>

  <c:if test="${not empty turmasDoAluno}">
    <div class="list-group">
      <c:forEach items="${turmasDoAluno}" var="turma">
        <a href="${pageContext.request.contextPath}/turma/details?id=${turma.idTurma}" class="list-group-item">
          <h4 class="list-group-item-heading">${turma.nomeTurma} - ${turma.anoSemestre}</h4>
          <p class="list-group-item-text">
            <strong>Disciplina:</strong> ${turma.disciplina.nomeDisciplina}<br>
            <strong>Professor:</strong> ${turma.professorResponsavel.nome}
          </p>
        </a>
      </c:forEach>
    </div>
  </c:if>
  <c:if test="${empty turmasDoAluno}">
    <div class="alert alert-info">
      Você ainda não está inscrito em nenhuma turma.
    </div>
  </c:if>
</div>

<%@include file="/view/include/scripts.jsp"%>
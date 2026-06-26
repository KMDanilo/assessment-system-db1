<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Realizando Avaliação</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">

  <form action="${pageContext.request.contextPath}/avaliacao/submeter" method="post">

    <input type="hidden" name="idRealizacao" value="${realizacao.idRealizacao}">
    <input type="hidden" name="idAvaliacao" value="${realizacao.avaliacao.idAvaliacao}">

    <div class="page-header">
      <h1>Respondendo: <c:out value="${realizacao.avaliacao.titulo}"/></h1>
      <p class="lead">Tempo disponível: ${realizacao.avaliacao.tempoDisponivelMinutos} minutos.</p>
    </div>

    <c:forEach var="questao" items="${questoesList}" varStatus="loop">
      <div class="panel panel-default">
        <div class="panel-heading">
          <h3 class="panel-title"><b>Questão ${loop.count}:</b> <c:out value="${questao.enunciado}"/></h3>
        </div>
        <div class="panel-body">
          <c:if test="${questao.tipoQuestao == 'OBJETIVA'}">
            <c:forEach var="opcao" items="${questao.opcoes}">
              <div class="radio">
                <label>
                  <input type="radio" name="resposta_q_${questao.idQuestao}" value="${opcao.idOpcao}" required>
                  <c:out value="${opcao.textoOpcao}"/>
                </label>
              </div>
            </c:forEach>
          </c:if>

          <c:if test="${questao.tipoQuestao == 'SUBJETIVA'}">
            <textarea class="form-control" name="resposta_q_${questao.idQuestao}" rows="5" placeholder="Digite sua resposta aqui..."></textarea>
          </c:if>
        </div>
      </div>
    </c:forEach>

    <hr>
    <button type="submit" class="btn btn-primary btn-lg btn-block" onclick="return confirm('Tem certeza que deseja finalizar e enviar a avaliação? Esta ação não pode ser desfeita.');">
      Finalizar e Enviar Avaliação
    </button>

  </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
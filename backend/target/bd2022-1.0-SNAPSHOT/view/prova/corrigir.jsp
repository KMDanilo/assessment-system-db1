<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
  <title>Correção de Avaliação</title>
  <%@include file="/view/include/head.jsp" %>
  <style>
    .questao-box { border: 1px solid #ddd; border-radius: 5px; padding: 15px; margin-bottom: 20px; }
    .opcao-correta { color: green; font-weight: bold; }
    .opcao-aluno { background-color: #dff0d8; }
  </style>
</head>
<body>
<div class="container">
  <h1>Correção da Avaliação: <c:out value="${realizacao.avaliacao.titulo}"/></h1>
  <h4>Aluno: <c:out value="${realizacao.aluno.nome}"/></h4>
  <hr>

  <form action="${pageContext.request.contextPath}/prova/salvar-correcao" method="post">
    <input type="hidden" name="id_realizacao" value="${realizacao.idRealizacao}">


    <c:forEach var="questao" items="${questoesDaProva}" varStatus="loop">

      <c:set var="respostaDoAluno" value="${respostasMap[questao.idQuestao]}" />

      <div class="questao-box">
        <h5>Questão ${loop.count}: <c:out value="${questao.enunciado}"/></h5>
        <hr>


        <c:if test="${questao.tipoQuestao == 'OBJETIVA'}">
          <p><strong>Resposta do Aluno:</strong></p>
          <ul>
            <c:forEach var="opcao" items="${questao.opcoes}">
              <li class="${opcao.correta ? 'opcao-correta' : ''} ${not empty respostaDoAluno && respostaDoAluno.opcaoEscolhida.idOpcao == opcao.idOpcao ? 'opcao-aluno' : ''}">
                <c:out value="${opcao.textoOpcao}"/>
                <c:if test="${opcao.correta}"> (Correta)</c:if>
                <c:if test="${not empty respostaDoAluno && respostaDoAluno.opcaoEscolhida.idOpcao == opcao.idOpcao}"> (Resposta do Aluno)</c:if>
              </li>
            </c:forEach>
          </ul>
        </c:if>


        <c:if test="${questao.tipoQuestao == 'SUBJETIVA'}">
          <p><strong>Resposta do Aluno:</strong></p>
          <div class="well">
            <c:out value="${not empty respostaDoAluno ? respostaDoAluno.textoResposta : 'Não respondeu.'}"/>
          </div>
          <div class="form-group" style="margin-top: 15px;">
            <label for="nota_q_${questao.idQuestao}">Atribuir Nota:</label>
            <input type="number" step="0.01" class="form-control" style="width: 120px;"
                   id="nota_q_${questao.idQuestao}"
                   name="nota_q_${questao.idQuestao}"
                   value="${respostaDoAluno.notaAtribuidaQuestao}"
                   placeholder="Nota">
          </div>
        </c:if>
      </div>
    </c:forEach>

    <button type="submit" class="btn btn-primary btn-lg">Salvar Correção</button>
    <a href="${pageContext.request.contextPath}/avaliacao/submissoes?id_avaliacao=${realizacao.avaliacao.idAvaliacao}" class="btn btn-default btn-lg">Voltar</a>
  </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
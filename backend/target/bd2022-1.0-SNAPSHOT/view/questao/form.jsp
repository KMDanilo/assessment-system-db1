<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<form action="${pageContext.request.contextPath}/questao/${not empty questao ? 'update' : 'create'}" method="post">

  <c:if test="${not empty questao}">
    <input type="hidden" name="id" value="${questao.idQuestao}">
  </c:if>

  <input type="hidden" name="idProfessorCriador" value="${sessionScope.usuarioLogado.idUsuario}">

  <div class="form-group">
    <label for="enunciado">Enunciado da Questão</label>
    <textarea class="form-control" id="enunciado" name="enunciado" rows="4" required>${questao.enunciado}</textarea>
  </div>

  <div class="form-group">
    <label for="tipoQuestao">Tipo da Questão</label>
    <select class="form-control" id="tipoQuestao" name="tipoQuestao" required>
      <option value="OBJETIVA" ${questao.tipoQuestao == 'OBJETIVA' ? 'selected' : ''}>Objetiva</option>
      <option value="SUBJETIVA" ${questao.tipoQuestao == 'SUBJETIVA' ? 'selected' : ''}>Subjetiva</option>
    </select>
  </div>

  <hr>

  <div id="secao-objetiva">
    <h4>Opções (marque a correta)</h4>
    <div id="opcoes-container">
      <c:if test="${not empty questao.opcoes}">
        <c:forEach var="opcao" items="${questao.opcoes}" varStatus="loop">
          <div class="input-group" style="margin-bottom: 10px;">
              <span class="input-group-addon">
                  <input type="radio" name="opcaoCorreta" value="${loop.index}" ${opcao.correta ? 'checked' : ''} required>
              </span>
            <input type="text" class="form-control" name="textoOpcao" value="<c:out value='${opcao.textoOpcao}'/>" placeholder="Texto da opção">
          </div>
        </c:forEach>
      </c:if>
    </div>
    <button type="button" id="btn-add-opcao" class="btn btn-info btn-sm" style="margin-top:10px;">Adicionar Opção</button>
  </div>

  <div id="secao-subjetiva">
    <h4>Gabarito Descritivo</h4>
    <div class="form-group">
      <textarea class="form-control" name="gabaritoDescritivo" rows="4">${questao.gabaritoDescritivo}</textarea>
    </div>
  </div>

  <hr>
  <button type="submit" class="btn btn-primary">${not empty questao ? 'Atualizar Questão' : 'Salvar Nova Questão'}</button>
  <a href="${pageContext.request.contextPath}/questao" class="btn btn-default">Cancelar</a>
</form>
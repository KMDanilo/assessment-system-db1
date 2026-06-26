<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Detalhes da Turma</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Detalhes da Turma: <c:out value="${turma.nomeTurma}"/></h1>
  <p><strong>Disciplina:</strong> <c:out value="${turma.disciplina.nomeDisciplina}"/></p>
  <p><strong>Professor:</strong> <c:out value="${turma.professorResponsavel.nome}"/></p>
  <hr>

  <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
  <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

  <c:if test="${sessionScope.papel == 'PROFESSOR' and sessionScope.usuarioLogado.idUsuario == turma.professorResponsavel.idUsuario}">
    <p>
      <a href="${pageContext.request.contextPath}/bimestre/create?turma_id=${turma.idTurma}" class="btn btn-success">Adicionar Novo Bimestre</a>
    </p>

    <h3>Inscrever Novo Aluno</h3>
    <form action="${pageContext.request.contextPath}/inscricao/create" method="post" class="form-inline">
      <input type="hidden" name="idTurma" value="${turma.idTurma}">
      <div class="form-group">
        <select name="idAluno" class="form-control" required>
          <option value="">-- Selecione um aluno para inscrever --</option>
          <c:forEach var="aluno" items="${alunosNaoInscritos}">
            <option value="${aluno.idUsuario}">${aluno.nome} (Matrícula: ${aluno.matricula})</option>
          </c:forEach>
        </select>
      </div>
      <button type="submit" class="btn btn-primary" style="margin-left: 10px;">Inscrever</button>
    </form>
    <hr>
  </c:if>

  <h3>Alunos Inscritos</h3>
  <table class="table table-striped table-hover">
    <thead><tr><th>Matrícula</th><th>Nome</th><th>Ações</th></tr></thead>
    <tbody>
    <c:choose>
      <c:when test="${not empty alunosInscritos}">
        <c:forEach var="aluno" items="${alunosInscritos}">
          <tr>
            <td>${aluno.matricula}</td>
            <td>${aluno.nome}</td>
            <td>
              <c:if test="${sessionScope.papel == 'PROFESSOR' and sessionScope.usuarioLogado.idUsuario == turma.professorResponsavel.idUsuario}">
                <a href="${pageContext.request.contextPath}/inscricao/delete?idAluno=${aluno.idUsuario}&idTurma=${turma.idTurma}" class="btn btn-danger btn-xs" onclick="return confirm('Tem certeza que deseja desinscrever este aluno?');">
                  Desinscrever
                </a>
              </c:if>
            </td>
          </tr>
        </c:forEach>
      </c:when>
      <c:otherwise>
        <tr>
          <td colspan="3">Nenhum aluno inscrito nesta turma.</td>
        </tr>
      </c:otherwise>
    </c:choose>
    </tbody>
  </table>

  <%-- BOTÃO "VOLTAR" COM LÓGICA CONDICIONAL --%>
  <c:choose>
    <c:when test="${sessionScope.papel == 'ALUNO'}">
      <a href="${pageContext.request.contextPath}/aluno/turmas" class="btn btn-default">Voltar para Minhas Turmas</a>
    </c:when>
    <c:otherwise>
      <a href="${pageContext.request.contextPath}/turma" class="btn btn-default">Voltar para a lista de turmas</a>
    </c:otherwise>
  </c:choose>

</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
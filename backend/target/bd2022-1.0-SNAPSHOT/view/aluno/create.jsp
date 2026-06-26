<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <title>Novo Aluno</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Novo Aluno</h1><hr>
  <form action="${pageContext.request.contextPath}/aluno/create" method="post">
    <div class="form-group">
      <label for="nome">Nome Completo</label>
      <input type="text" class="form-control" id="nome" name="nome" required>
    </div>
    <div class="form-group">
      <label for="email">Email</label>
      <input type="email" class="form-control" id="email" name="email" required>
    </div>
    <div class="form-group">
      <label for="matricula">Matrícula</label>
      <input type="text" class="form-control" id="matricula" name="matricula" required>
    </div>
    <div class="form-group">
      <label for="senha">Senha</label>
      <input type="password" class="form-control password-input" id="senha" name="senha" required>
    </div>
    <div class="form-group">
      <label for="senha-confirm">Confirmar Senha</label>
      <input type="password" class="form-control password-confirm" id="senha-confirm" required>
      <p class="help-block"></p>
    </div>
    <button type="submit" class="btn btn-success">Salvar</button>
    <a href="${pageContext.request.contextPath}/aluno" class="btn btn-default">Cancelar</a>
  </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
  <%@include file="/view/include/head.jsp" %>
  <title>Editar Professor</title>
</head>
<body>
<div class="container">
  <h1>Editar Professor</h1>
  <hr>
  <form action="${pageContext.request.contextPath}/professor" method="post">
    <input type="hidden" name="id" value="${professor.idUsuario}">

    <div class="form-group">
      <label for="nome">Nome Completo</label>
      <input type="text" class="form-control" id="nome" name="nome" value="${professor.nome}" required>
    </div>
    <div class="form-group">
      <label for="email">Email</label>
      <input type="email" class="form-control" id="email" name="email" value="${professor.email}" required>
    </div>

    <p class="text-muted">Deixe os campos de senha em branco para não a alterar.</p>
    <div class="form-group">
      <label for="senha">Nova Senha</label>
      <input type="password" class="form-control password-input" id="senha" name="senha">
    </div>
    <div class="form-group">
      <label for="senha-confirm">Confirmar Nova Senha</label>
      <input type="password" class="form-control password-confirm" id="senha-confirm">
      <p class="help-block"></p>
    </div>

    <button type="submit" class="btn btn-primary">Atualizar</button>
    <a href="${pageContext.request.contextPath}/professor" class="btn btn-default">Cancelar</a>
  </form>
</div>

<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
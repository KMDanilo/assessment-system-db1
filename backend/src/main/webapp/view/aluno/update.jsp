<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Editar Aluno</title>
  <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
  <h1>Editar Aluno</h1><hr>
  <form action="${pageContext.request.contextPath}/aluno" method="post">
    <input type="hidden" name="id" value="${aluno.idUsuario}">
    <div class="form-group">
      <label for="nome">Nome Completo</label>
      <input type="text" class="form-control" id="nome" name="nome" value="${aluno.nome}" required>
    </div>
    <div class="form-group">
      <label for="email">Email</label>
      <input type="email" class="form-control" id="email" name="email" value="${aluno.email}" required>
    </div>
    <div class="form-group">
      <label for="matricula">Matrícula</label>
      <input type="text" class="form-control" id="matricula" name="matricula" value="${aluno.matricula}" required>
    </div>
    <p class="text-muted">Deixe os campos de senha em branco para não a alterar.</p>

    <button type="submit" class="btn btn-primary">Atualizar</button>
    <a href="${pageContext.request.contextPath}/aluno" class="btn btn-default">Cancelar</a>
  </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
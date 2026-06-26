<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp"  %>
    <title>Acadêmico: Novo Usuário</title>
</head>
<body>
<div class="container">
    <h2 class="text-center">Inserção de um novo usuário</h2>

    <form
            class="form"
            action="${pageContext.servletContext.contextPath}/usuario/create"
            method="POST">

        <div class="form-group">
            <label for="usuario-nome" class="control-label">Nome Completo</label>
            <input id="usuario-nome" class="form-control" type="text" name="nome" required autofocus/>
        </div>

        <div class="form-group">
            <label class="control-label" for="usuario-email">Email</label>
            <input id="usuario-email" class="form-control" type="email" name="email" required/>
            <p class="help-block"></p> </div>

        <div class="form-group">
            <label class="control-label">Senha</label>
            <input class="form-control password-input"
                   type="password" name="senha"
                   pattern=".{4,}" required title="Pelo menos 4 caracteres."/>
        </div>

        <div class="form-group">
            <label class="control-label">Confirmar senha</label>
            <input class="form-control password-confirm"
                   type="password" name="senha-confirmacao"
                   pattern=".{4,}" required title="Pelo menos 4 caracteres."/>
            <p class="help-block"></p>
        </div>

        <div class="text-center">
            <button class="btn btn-lg btn-primary" type="submit">Salvar</button>
            <a href="${pageContext.request.contextPath}/usuario" class="btn btn-lg btn-default">Cancelar</a>
        </div>
    </form>
</div>

<%@include file="/view/include/scripts.jsp"%>
<script src="${pageContext.servletContext.contextPath}/assets/js/usuario-scripts.js"></script>

</body>
</html>
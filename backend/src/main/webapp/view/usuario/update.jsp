<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@taglib tagdir="/WEB-INF/tags/session" prefix="session"%>
<session:my_user context="${pageContext.servletContext.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp"  %>
    <title>Acadêmico: Editar Usuário</title>
</head>
<body>
<div class="container">
    <h2 class="text-center">Edição do usuário <c:out value="${usuario.nome}"/></h2>

    <form
            class="form"
            action="${pageContext.servletContext.contextPath}/usuario/update"
            method="POST">

        <input type="hidden" name="id" value="${usuario.idUsuario}">

        <div class="form-group">
            <label for="usuario-nome" class="control-label">Nome Completo</label>
            <input id="usuario-nome" class="form-control" type="text" name="nome" value="${usuario.nome}" required/>
        </div>

        <div class="form-group">
            <label class="control-label" for="usuario-email">Email</label>
            <input id="usuario-email" class="form-control" type="email" name="email" value="${usuario.email}" data-original-value="${usuario.email}" required autofocus/>
            <p class="help-block"></p>
        </div>

        <p class="text-muted">Deixe os campos de senha em branco para não a alterar.</p>
        <div class="form-group">
            <label class="control-label">Nova Senha</label>
            <input class="form-control password-input" type="password" name="senha" pattern=".{4,}" title="Pelo menos 4 caracteres."/>
        </div>
        <div class="form-group">
            <label class="control-label">Confirmar Nova Senha</label>
            <input class="form-control password-confirm" type="password" name="senha-confirmacao" pattern=".{4,}" title="Pelo menos 4 caracteres."/>
            <p class="help-block"></p>
        </div>

        <div class="text-center">
            <button class="btn btn-lg btn-primary" type="submit">Salvar Alterações</button>
            <a href="${pageContext.request.contextPath}/usuario" class="btn btn-lg btn-default">Cancelar</a>
        </div>
    </form>
</div>

<%@include file="/view/include/scripts.jsp"%>
<script src="${pageContext.servletContext.contextPath}/assets/js/usuario-scripts.js"></script>
</body>
</html>
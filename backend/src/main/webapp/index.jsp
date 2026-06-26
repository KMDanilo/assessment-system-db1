<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp"  %>
    <title>Acadêmico: Login</title>
    <style>
        .form-signin {
            max-width: 330px;
            padding: 15px;
            margin: 0 auto;
        }
    </style>
</head>
<body>
<div class="container">
    <form class="form-signin" action="${pageContext.servletContext.contextPath}/login" method="POST">
        <h2 class="form-signin-heading text-center">Por favor, faça login.</h2>

        <c:if test="${not empty sessionScope.error}">
            <div class="alert alert-danger" role="alert">
                    ${sessionScope.error}
            </div>
            <c:remove var="error" scope="session" />
        </c:if>

        <label for="inputEmail" class="sr-only">Email</label>
        <input id="inputEmail" class="form-control" type="email" name="email" placeholder="Seu Email" required autofocus>

        <label for="inputPassword" class="sr-only">Senha</label>
        <input id="inputPassword" class="form-control" type="password" name="senha" placeholder="Sua Senha" required style="margin-top: 10px;">

        <p class="help-block" style="margin-top: 15px;">Ainda não é cadastrado?
            <a href="${pageContext.servletContext.contextPath}/aluno/create">
                Clique aqui
            </a>
        </p>

        <button class="btn btn-lg btn-primary btn-block" type="submit">Login</button>
    </form>
</div>

<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
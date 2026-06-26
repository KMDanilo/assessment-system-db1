<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib tagdir="/WEB-INF/tags/session" prefix="session"%>
<session:my_user context="${pageContext.servletContext.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp"  %>
    <title>Acadêmico: Início</title>
</head>
<body>
<div class="container">

    <div class="jumbotron">
        <h1>Bem-vindo, <c:out value="${sessionScope.usuarioLogado.nome}"/>!</h1>
        <p>Este é o sistema acadêmico da disciplina de Bancos de Dados.</p>
        <p>Seu papel no sistema é: <strong><c:out value="${sessionScope.papel}"/></strong></p>
        <hr>

        <c:if test="${sessionScope.papel == 'ADMINISTRADOR'}">
            <h4>Painel do Administrador</h4>
            <p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/usuario">Gerenciar Usuários</a>
                <a class="btn btn-info" href="${pageContext.request.contextPath}/disciplina">Gerenciar Disciplinas</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/professor">Gerenciar Professores</a>
                <a class="btn btn-warning" href="${pageContext.request.contextPath}/aluno">Gerenciar Alunos</a>
                <a class="btn btn-success" href="${pageContext.request.contextPath}/turma">Gerenciar Turmas</a>
                <a class="btn btn-light" href="${pageContext.request.contextPath}/relatorios"><i class="fa fa-bar-chart"></i> Ver Relatórios</a>
            </p>
        </c:if>

        <c:if test="${sessionScope.papel == 'PROFESSOR'}">
            <h4>Painel do Professor</h4>
            <p>
                <a class="btn btn-success" href="${pageContext.request.contextPath}/turma">Gerenciar Turmas</a>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/questao">Banco de Questões</a>
                <a class="btn btn-danger" href="${pageContext.request.contextPath}/avaliacao">Gerenciar Avaliações</a>
                <a class="btn btn-light" href="${pageContext.request.contextPath}/relatorios"><i class="fa fa-bar-chart"></i> Ver Relatórios</a>
            </p>
        </c:if>

        <c:if test="${sessionScope.papel == 'ALUNO'}">
            <h4>Painel do Aluno</h4>
            <p>
                <a class="btn btn-lg btn-primary" href="${pageContext.request.contextPath}/aluno/turmas">Minhas Turmas</a>
                <a class="btn btn-lg btn-success" href="${pageContext.request.contextPath}/aluno/provas">Realizar Avaliações</a>
                <a class="btn btn-lg btn-info" href="${pageContext.request.contextPath}/aluno/notas">Minhas Notas</a>
                <a class="btn btn-lg btn-secondary" href="${pageContext.request.contextPath}/aluno/relatorios"><i class="fa fa-bar-chart"></i> Meu Desempenho</a>
            </p>
        </c:if>

        <hr>
        <p>
            <a class="btn btn-default"
               href="${pageContext.request.contextPath}/logout"
               data-toggle="tooltip"
               data-original-title="Logout">
                <i class="fa fa-sign-out"></i> Sair do Sistema
            </a>
        </p>

    </div>
</div>

<%@include file="/view/include/scripts.jsp"%>
</body>
</html>
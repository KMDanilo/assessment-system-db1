<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp" %>
    <title>Editar Disciplina</title>
</head>
<body>
<div class="container">
    <h1>Editar Disciplina</h1>
    <hr>
    <form action="${pageContext.request.contextPath}/disciplina" method="post">
        <input type="hidden" name="id" value="${disciplina.idDisciplina}">
        <div class="form-group">
            <label for="nomeDisciplina">Nome da Disciplina</label>
            <input type="text" class="form-control" id="nomeDisciplina" name="nomeDisciplina" value="${disciplina.nomeDisciplina}" required>
        </div>
        <div class="form-group">
            <label for="descricao">Descrição</label>
            <textarea class="form-control" id="descricao" name="descricao" rows="3">${disciplina.descricao}</textarea>
        </div>
        <div class="form-group">
            <label for="qtdHoras">Carga Horária (Semestre)</label>
            <input type="number" class="form-control" id="qtdHoras" name="qtdHoras" value="${disciplina.qtdHorasSemestrePadrao}" required min="1">
        </div>
        <button type="submit" class="btn btn-primary">Atualizar</button>
        <a href="${pageContext.request.contextPath}/disciplina" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
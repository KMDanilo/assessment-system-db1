<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp" %>
    <title>Nova Disciplina</title>
</head>
<body>
<div class="container">
    <h1>Nova Disciplina</h1>
    <hr>
    <form action="${pageContext.request.contextPath}/disciplina" method="post">
        <div class="form-group">
            <label for="nomeDisciplina">Nome da Disciplina</label>
            <input type="text" class="form-control" id="nomeDisciplina" name="nomeDisciplina" required>
        </div>
        <div class="form-group">
            <label for="descricao">Descrição</label>
            <textarea class="form-control" id="descricao" name="descricao" rows="3"></textarea>
        </div>
        <div class="form-group">
            <label for="qtdHoras">Carga Horária (Semestre)</label>
            <input type="number" class="form-control" id="qtdHoras" name="qtdHoras" required min="1">
        </div>
        <button type="submit" class="btn btn-success">Salvar</button>
        <a href="${pageContext.request.contextPath}/disciplina" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
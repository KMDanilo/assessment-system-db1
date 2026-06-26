<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Novo Bimestre</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Novo Bimestre</h1>
    <p>Adicionando um bimestre para a Turma ID: <strong>${turmaId}</strong></p>
    <hr>

    <form action="${pageContext.request.contextPath}/bimestre/create" method="post">

        <input type="hidden" name="turma_id" value="${turmaId}">

        <div class="form-group">
            <label for="numero_bimestre">Número do Bimestre</label>
            <select class="form-control" id="numero_bimestre" name="numero_bimestre" required>
                <option value="">-- Selecione --</option>
                <option value="1">1º Bimestre</option>
                <option value="2">2º Bimestre</option>
            </select>
        </div>

        <div class="form-group">
            <label for="status">Status</label>
            <select class="form-control" id="status" name="status" required>
                <option value="Aberto">Aberto</option>
                <option value="Fechado">Fechado</option>
            </select>
        </div>

        <div class="form-group">
            <label for="data_inicio">Data de Início (Opcional)</label>
            <input type="date" class="form-control" id="data_inicio" name="data_inicio">
        </div>

        <div class="form-group">
            <label for="data_fim">Data de Fim (Opcional)</label>
            <input type="date" class="form-control" id="data_fim" name="data_fim">
        </div>

        <button type="submit" class="btn btn-success">Salvar Bimestre</button>
        <a href="${pageContext.request.contextPath}/turma/details?id=${turmaId}" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
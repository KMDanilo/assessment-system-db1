<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html>
<head>
    <title>Banco de Questões</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Banco de Questões</h1><hr>

    <c:if test="${not empty sessionScope.error}"><div class="alert alert-danger">${sessionScope.error}</div><c:remove var="error" scope="session" /></c:if>
    <c:if test="${not empty sessionScope.success}"><div class="alert alert-success">${sessionScope.success}</div><c:remove var="success" scope="session" /></c:if>

    <p>
        <a href="${pageContext.request.contextPath}/questao/create" class="btn btn-success">Nova Questão</a>
        <a href="${pageContext.request.contextPath}/" class="btn btn-default">Voltar ao Painel</a>
    </p>

    <table class="table table-striped">
        <thead>
        <tr>
            <th>ID</th>
            <th>Enunciado (início)</th>
            <th>Tipo</th>
            <th>Professor Criador</th>
            <th>Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="questao" items="${questaoList}">
            <tr>
                <td>${questao.idQuestao}</td>
                <td>
                    <c:set var="enunciadoCurto" value="${questao.enunciado}"/>
                    <c:if test="${fn:length(enunciadoCurto) > 70}">
                        <c:set var="enunciadoCurto" value="${fn:substring(enunciadoCurto, 0, 70)}..."/>
                    </c:if>
                    <c:out value="${enunciadoCurto}"/>
                </td>
                <td>${questao.tipoQuestao}</td>
                <td><c:out value="${questao.professorCriador.nome}"/></td>
                <td>
                    <a href="${pageContext.request.contextPath}/questao/update?id=${questao.idQuestao}" class="btn btn-primary btn-sm">Editar/Ver</a>

                    <button type="button" class="btn btn-danger btn-sm js-delete-questao" data-id="${questao.idQuestao}">
                        Excluir
                    </button>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<form id="form-delete" action="${pageContext.request.contextPath}/questao/delete" method="post" style="display: none;">
    <input type="hidden" name="id" id="delete-id">
</form>

<%@include file="/view/include/scripts.jsp" %>

<script>
    $(document).ready(function() {
        $('.js-delete-questao').on('click', function(e) {
            e.preventDefault();
            var questaoId = $(this).data('id');

            if (confirm('Tem certeza que deseja excluir a questão ID ' + questaoId + '?')) {
                $('#delete-id').val(questaoId);
                $('#form-delete').submit();
            }
        });
    });
</script>

</body>
</html>
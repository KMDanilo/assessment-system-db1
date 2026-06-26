<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Editar Questão</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Editar Questão #${questao.idQuestao}</h1><hr>
    <%@include file="form.jsp" %>
</div>
<%@include file="/view/include/scripts.jsp" %>
<script src="${pageContext.request.contextPath}/assets/js/questao-form.js"></script>
</body>
</html>
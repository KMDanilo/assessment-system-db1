<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib tagdir="/WEB-INF/tags/session" prefix="session"%>
<session:my_user context="${pageContext.servletContext.contextPath}"/>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <%@include file="/view/include/head.jsp"  %>
    <title>Acadêmico: Gerenciar Usuários</title>
</head>
<body>
<div class="container">


    <h1>Gerenciamento de Usuários</h1>
    <hr>

    <c:if test="${not empty sessionScope.error}">
        <div class="alert alert-danger" role="alert">${sessionScope.error}</div>
        <c:remove var="error" scope="session" />
    </c:if>
    <c:if test="${not empty sessionScope.success}">
        <div class="alert alert-success" role="alert">${sessionScope.success}</div>
        <c:remove var="success" scope="session" />
    </c:if>

    <p>
        <a class="btn btn-success" href="${pageContext.request.contextPath}/usuario/create">
            <i class="fa fa-plus"></i> Inserir Novo Usuário
        </a>
        <a class="btn btn-default" href="${pageContext.request.contextPath}/">
            <i class="fa fa-arrow-left"></i> Voltar ao Painel
        </a>
    </p>


    <table class="table table-striped table-hover">
        <thead>
        <tr>
            <th class="col-lg-1 h4">ID</th>
            <th class="col-lg-5 h4">Nome</th>
            <th class="col-lg-4 h4">Email</th>
            <th class="col-lg-2 h4 text-center">Ações</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="usuario" items="${usuarioList}">
            <tr>
                <td><span class="h4"><c:out value="${usuario.idUsuario}"/></span></td>
                <td><span class="h4"><c:out value="${usuario.nome}"/></span></td>
                <td>
                    <a class="link_visualizar_usuario" href="#" data-href="${pageContext.servletContext.contextPath}/usuario/read?id=${usuario.idUsuario}">
                        <span class="h4"><c:out value="${usuario.email}"/></span>
                    </a>
                </td>
                <td class="text-center">
                    <a class="btn btn-default" href="${pageContext.servletContext.contextPath}/usuario/update?id=${usuario.idUsuario}" data-toggle="tooltip" data-original-title="Editar">
                        <i class="fa fa-pencil"></i>
                    </a>
                    <a class="btn btn-default link_excluir_usuario" href="#" data-href="${pageContext.servletContext.contextPath}/usuario/delete?id=${usuario.idUsuario}" data-toggle="tooltip" data-original-title="Excluir">
                        <i class="fa fa-trash"></i>
                    </a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>

    <hr>
    <a class="btn btn-default" href="${pageContext.servletContext.contextPath}/logout" data-toggle="tooltip" data-original-title="Logout">
        <i class="fa fa-sign-out"></i> Sair do Sistema
    </a>

    <div class="modal fade modal-visualizar-usuario">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h4 class="modal-title">Detalhes do Usuário</h4>
                    <button class="close" type="button" data-dismiss="modal"><span>&times;</span></button>
                </div>
                <div class="modal-body">
                    <p class="p_id"></p>
                    <p class="p_nome"></p>
                    <p class="p_email"></p>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-primary" type="button" data-dismiss="modal">Fechar</button>
                </div>
            </div>
        </div>
    </div>

        <div class="modal fade modal_excluir_usuario" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h4 class="modal-title">Confirmar Exclusão</h4>
                        <button type="button" class="close" data-dismiss="modal" aria-label="Close"><span aria-hidden="true">&times;</span></button>
                    </div>
                    <div class="modal-body">
                        <p>Você tem certeza que deseja excluir este usuário? Esta ação não pode ser desfeita.</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-default" data-dismiss="modal">Cancelar</button>
                        <a href="#" class="btn btn-danger link_confirmacao_excluir_usuario">Confirmar Exclusão</a>
                    </div>
                </div></div></div>```
</div>

<%@include file="/view/include/scripts.jsp"%>

<script>

    $(function() {
        $('.link_excluir_usuario').on('click', function(e) {

            e.preventDefault();


            var deleteUrl = $(this).data('href');


            $('.link_confirmacao_excluir_usuario').attr('href', deleteUrl);


            $('.modal_excluir_usuario').modal('show');
        });
    });
</script>

</body>
</html>
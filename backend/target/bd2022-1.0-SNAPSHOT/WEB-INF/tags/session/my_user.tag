<%@tag description="User authentication handler" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@attribute name="context" required="true"%>


<c:if test="${empty sessionScope.usuarioLogado}">
    <c:redirect url="/" />
</c:if>
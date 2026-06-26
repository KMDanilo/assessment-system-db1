<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Editar Avaliação</title>
    <%@include file="/view/include/head.jsp" %>
</head>
<body>
<div class="container">
    <h1>Editar Avaliação #${avaliacao.idAvaliacao}</h1><hr>

    <form action="${pageContext.request.contextPath}/avaliacao/update" method="post">
        <input type="hidden" name="idAvaliacao" value="${avaliacao.idAvaliacao}">

        <h4>1. Informações Gerais</h4>
        <div class="form-group">
            <label for="titulo">Título da Avaliação</label>
            <input type="text" class="form-control" id="titulo" name="titulo" value="<c:out value='${avaliacao.titulo}'/>" required>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label for="idBimestre">Bimestre</label>
                    <select class="form-control" id="idBimestre" name="idBimestre" required>
                        <option value="" disabled>Selecione...</option>
                        <c:forEach var="bimestre" items="${turmasDoProfessor}">
                            <option value="${bimestre.idBimestre}" ${avaliacao.bimestre.idBimestre == bimestre.idBimestre ? 'selected' : ''}>
                                    ${bimestre.turma.nomeTurma} - ${bimestre.numeroBimestre}º Bimestre
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="col-md-6">
            </div>
        </div>
        <div class="row" style="margin-top: 15px;">
            <div class="col-md-6">
                <div class="form-group">
                    <label for="dataHoraDisponibilizacao">Data e Hora de Disponibilização</label>
                    <fmt:formatDate value="${avaliacao.dataHoraDisponibilizacao}" pattern="yyyy-MM-dd'T'HH:mm" var="dataHoraFormatada" type="both" />
                    <input type="datetime-local" class="form-control" id="dataHoraDisponibilizacao" name="dataHoraDisponibilizacao" value="${dataHoraFormatada}" required>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label for="tempoDisponivel">Tempo Disponível (minutos)</label>
                    <input type="number" class="form-control" id="tempoDisponivel" name="tempoDisponivel" min="1" value="${avaliacao.tempoDisponivelMinutos}" required>
                </div>
            </div>
        </div>

        <hr>
        <h4>2. Seleção de Questões</h4>
        <p>Selecione as questões que farão parte desta avaliação e defina o valor de cada uma.</p>

        <c:set var="questoesSalvas" value="${avaliacao.questoesDaAvaliacao}" />

        <table class="table table-condensed">
            <thead>
            <tr>
                <th>Incluir?</th>
                <th>ID</th>
                <th>Enunciado</th>
                <th>Tipo</th>
                <th>Valor da Questão</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="q" items="${questoesDoProfessor}">
                <c:set var="questaoJaSelecionada" value="${false}" />
                <c:set var="valorDaQuestao" value="" />
                <c:forEach var="qSalva" items="${questoesSalvas}">
                    <c:if test="${q.idQuestao == qSalva.questao.idQuestao}">
                        <c:set var="questaoJaSelecionada" value="${true}" />
                        <c:set var="valorDaQuestao" value="${qSalva.valorQuestao}" />
                    </c:if>
                </c:forEach>

                <tr>
                    <td>
                        <input type="checkbox" name="questoes" value="${q.idQuestao}" ${questaoJaSelecionada ? 'checked' : ''}>
                    </td>
                    <td>${q.idQuestao}</td>
                    <td><c:out value="${q.enunciado}"/></td>
                    <td>${q.tipoQuestao}</td>
                    <td>
                        <input type="number" step="0.01" min="0" class="form-control" style="width: 100px;"
                               name="valor_q_${q.idQuestao}" value="${valorDaQuestao}" placeholder="Ex: 2.5">
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <hr>
        <button type="submit" class="btn btn-primary">Atualizar Avaliação</button>
        <a href="${pageContext.request.contextPath}/avaliacao" class="btn btn-default">Cancelar</a>
    </form>
</div>
<%@include file="/view/include/scripts.jsp" %>
</body>
</html>
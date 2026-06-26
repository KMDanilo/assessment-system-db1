<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Relatório de Notas por Avaliação</title>
    <%@include file="/view/include/head.jsp" %>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
<div class="container">
    <h1>Relatório de Notas por Avaliação</h1>
    <hr>

    <h4>Minhas Notas</h4>
    <canvas id="graficoNotas" width="400" height="200"></canvas>

    <hr>
    <a href="${pageContext.request.contextPath}/aluno/relatorios" class="btn btn-default">
        <i class="fa fa-arrow-left"></i> Voltar para Relatórios
    </a>
</div>

<%@include file="/view/include/scripts.jsp"%>

<script>
    $(document).ready(function() {
        $.ajax({
            url: "${pageContext.request.contextPath}/api/relatorios/aluno/notas-por-avaliacao",
            method: 'GET',
            success: function(data) {
                const labels = data.map(item => item.tituloAvaliacao);
                const notas = data.map(item => item.mediaNotas);

                const ctx = document.getElementById('graficoNotas').getContext('2d');
                const meuGrafico = new Chart(ctx, {
                    type: 'bar',
                    data: {
                        labels: labels,
                        datasets: [{
                            label: 'Minha Nota',
                            data: notas,
                            backgroundColor: 'rgba(54, 162, 235, 0.6)',
                            borderColor: 'rgba(54, 162, 235, 1)',
                            borderWidth: 1
                        }]
                    },
                    options: {
                        scales: {
                            y: {
                                beginAtZero: true,
                                suggestedMax: 10
                            }
                        }
                    }
                });
            },
            error: function(jqXHR, textStatus, errorThrown) {
                alert("Erro ao carregar os dados do relatório: " + textStatus);
            }
        });
    });
</script>

</body>
</html>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Relatório de Média por Bimestre</title>
    <%@include file="/view/include/head.jsp" %>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
<div class="container">
    <h1>Relatório de Média por Bimestre</h1>
    <hr>

    <h4>Minha Média Geral por Bimestre</h4>
    <canvas id="graficoMedias" width="400" height="200"></canvas>

    <hr>
    <a href="${pageContext.request.contextPath}/aluno/relatorios" class="btn btn-default">
        <i class="fa fa-arrow-left"></i> Voltar para Relatórios
    </a>
</div>

<%@include file="/view/include/scripts.jsp"%>

<script>
    $(document).ready(function() {
        $.ajax({
            url: "${pageContext.request.contextPath}/api/relatorios/aluno/media-por-bimestre",
            method: 'GET',
            success: function(data) {
                const labels = data.map(item => item.numeroBimestre + 'º Bimestre');
                const medias = data.map(item => item.mediaGeral);

                const ctx = document.getElementById('graficoMedias').getContext('2d');
                const meuGrafico = new Chart(ctx, {
                    type: 'line',
                    data: {
                        labels: labels,
                        datasets: [{
                            label: 'Minha Média no Bimestre',
                            data: medias,
                            fill: false,
                            borderColor: 'rgba(75, 192, 192, 1)',
                            tension: 0.1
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
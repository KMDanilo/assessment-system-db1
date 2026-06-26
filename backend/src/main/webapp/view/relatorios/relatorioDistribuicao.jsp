<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Relatório Comparativo de Avaliações</title>
    <%@include file="/view/include/head.jsp" %>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
<div class="container">
    <h1>Relatório Comparativo de Avaliações</h1>
    <h3>Turma: <c:out value="${turma.nomeTurma}"/></h3>
    <hr>

    <h4>Distribuição de Notas por Faixa</h4>

    <canvas id="graficoDistribuicao" width="400" height="200"></canvas>

    <hr>
    <a href="${pageContext.request.contextPath}/relatorios/selecionar-turma?tipo=distribuicao" class="btn btn-default">
        <i class="fa fa-arrow-left"></i> Voltar para Seleção de Turma
    </a>
</div>

<%@include file="/view/include/scripts.jsp"%>

<script>
    $(document).ready(function() {
        const idTurma = "${turma.idTurma}";

        $.ajax({
            url: "${pageContext.request.contextPath}/api/relatorios/distribuicao-notas?id_turma=" + idTurma,
            method: 'GET',
            success: function(data) {

                const faixas = ['0 a 3.9', '4 a 5.9', '6 a 7.9', '8 a 10'];
                const avaliacoes = [...new Set(data.map(item => item.tituloAvaliacao))];

                const datasets = avaliacoes.map(titulo => {
                    return {
                        label: titulo,
                        data: faixas.map(faixa => {
                            const item = data.find(d => d.tituloAvaliacao === titulo && d.faixaDeNota === faixa);
                            return item ? item.quantidadeAlunos : 0;
                        }),
                        borderWidth: 1
                    };
                });

                const ctx = document.getElementById('graficoDistribuicao').getContext('2d');

                const meuGrafico = new Chart(ctx, {
                    type: 'bar',
                    data: {
                        labels: faixas,
                        datasets: datasets
                    },
                    options: {
                        scales: {
                            y: {
                                beginAtZero: true,
                                title: {
                                    display: true,
                                    text: 'Quantidade de Alunos'
                                }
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
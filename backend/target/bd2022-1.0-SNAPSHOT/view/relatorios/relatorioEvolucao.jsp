<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Relatório de Evolução da Turma</title>
  <%@include file="/view/include/head.jsp" %>
  <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>
<div class="container">
  <h1>Relatório de Evolução da Turma</h1>
  <h3>Turma: <c:out value="${turma.nomeTurma}"/></h3>
  <hr>

  <h4>Média Geral por Bimestre</h4>

  <canvas id="graficoEvolucao" width="400" height="200"></canvas>

  <hr>
  <a href="${pageContext.request.contextPath}/relatorios/selecionar-turma?tipo=evolucao" class="btn btn-default">
    <i class="fa fa-arrow-left"></i> Voltar para Seleção de Turma
  </a>
</div>

<%@include file="/view/include/scripts.jsp"%>

<script>
  $(document).ready(function() {
    const idTurma = "${turma.idTurma}";

    $.ajax({
      url: "${pageContext.request.contextPath}/api/relatorios/evolucao-bimestral?id_turma=" + idTurma,
      method: 'GET',
      success: function(data) {

        const labels = data.map(item => item.numeroBimestre + 'º Bimestre');
        const medias = data.map(item => item.mediaGeral);

        const ctx = document.getElementById('graficoEvolucao').getContext('2d');

        const meuGrafico = new Chart(ctx, {
          type: 'bar',
          data: {
            labels: labels,
            datasets: [{
              label: 'Média Geral da Turma',
              data: medias,
              backgroundColor: 'rgba(75, 192, 192, 0.6)',
              borderColor: 'rgb(75, 192, 192)',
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
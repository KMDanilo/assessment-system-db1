package controller;

import dao.DAOFactory;
import dao.InscricaoAlunoTurmaDAO;
import dao.RealizacaoAvaliacaoDAO;
import model.Aluno;
import model.RealizacaoAvaliacao;
import model.StatusRealizacaoEnum;
import model.Turma;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@WebServlet(name = "AlunoDashboardController", urlPatterns = {
        "/aluno/dashboard", "/aluno/turmas", "/aluno/notas", "/aluno/relatorios",
        "/aluno/relatorios/notas-por-avaliacao", "/aluno/relatorios/media-por-bimestre"
})
public class AlunoDashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ALUNO".equals(session.getAttribute("papel"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        String servletPath = request.getServletPath();
        Aluno alunoLogado = (Aluno) session.getAttribute("usuarioLogado");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            switch (servletPath) {
                case "/aluno/turmas":
                    exibirMinhasTurmas(request, response, daoFactory, alunoLogado);
                    break;
                case "/aluno/notas":
                    exibirMinhasNotas(request, response, daoFactory, alunoLogado);
                    break;
                case "/aluno/relatorios":
                    request.getRequestDispatcher("/view/aluno/relatorios_index.jsp").forward(request, response);
                    break;
                case "/aluno/relatorios/notas-por-avaliacao":
                    request.getRequestDispatcher("/view/aluno/relatorio_avaliacoes.jsp").forward(request, response);
                    break;
                case "/aluno/relatorios/media-por-bimestre":
                    request.getRequestDispatcher("/view/aluno/relatorio_bimestres.jsp").forward(request, response);
                    break;
                default:
                    exibirMinhasTurmas(request, response, daoFactory, alunoLogado);
                    break;
            }
        } catch (Exception e) {
            Logger.getLogger(AlunoDashboardController.class.getName()).log(Level.SEVERE, "Controller AlunoDashboard", e);
            session.setAttribute("error", "Ocorreu um erro inesperado: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/");
        }
    }

    private void exibirMinhasTurmas(HttpServletRequest request, HttpServletResponse response, DAOFactory daoFactory, Aluno aluno) throws SQLException, ServletException, IOException {
        InscricaoAlunoTurmaDAO iatDAO = daoFactory.getInscricaoAlunoTurmaDAO();
        List<Turma> turmas = iatDAO.findTurmasByAluno(aluno.getIdUsuario());
        request.setAttribute("turmasDoAluno", turmas);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/view/aluno/minhas_turmas.jsp");
        dispatcher.forward(request, response);
    }

    private void exibirMinhasNotas(HttpServletRequest request, HttpServletResponse response, DAOFactory daoFactory, Aluno aluno) throws SQLException, ServletException, IOException {
        RealizacaoAvaliacaoDAO raDAO = daoFactory.getRealizacaoAvaliacaoDAO();
        List<RealizacaoAvaliacao> todasRealizacoes = raDAO.findDisponiveisByAluno(aluno.getIdUsuario());

        List<RealizacaoAvaliacao> realizacoesComNota = todasRealizacoes.stream()
                .filter(r -> r.getStatusRealizacao() == StatusRealizacaoEnum.CONCLUIDA || r.getStatusRealizacao() == StatusRealizacaoEnum.CORRIGIDA)
                .collect(Collectors.toList());

        request.setAttribute("avaliacoesRealizadas", realizacoesComNota);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/view/aluno/minhas_notas.jsp");
        dispatcher.forward(request, response);
    }
}
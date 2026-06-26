package controller;

import com.google.gson.Gson;
import dao.AvaliacaoDAO;
import dao.DAOFactory;
import dao.TurmaDAO;
import model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "RelatorioController", urlPatterns = {
        "/relatorios",
        "/relatorios/selecionar-turma",
        "/api/relatorios/medias",
        "/api/relatorios/distribuicao-notas",
        "/api/relatorios/evolucao-bimestral",
        "/api/relatorios/aluno/notas-por-avaliacao",
        "/api/relatorios/aluno/media-por-bimestre"
})
public class RelatorioController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        String servletPath = request.getServletPath();

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            switch (servletPath) {
                case "/relatorios":
                    request.getRequestDispatcher("/view/relatorios/index.jsp").forward(request, response);
                    break;

                case "/relatorios/selecionar-turma":
                    String tipoRelatorio = request.getParameter("tipo");
                    request.setAttribute("tipoRelatorio", tipoRelatorio);

                    TurmaDAO turmaDAO = daoFactory.getTurmaDAO();
                    List<Turma> turmaList = turmaDAO.all();
                    request.setAttribute("turmaList", turmaList);
                    request.getRequestDispatcher("/view/relatorios/selecionar_turma.jsp").forward(request, response);
                    break;

                case "/api/relatorios/medias":
                    servirJsonMedias(request, response, daoFactory);
                    break;

                case "/api/relatorios/distribuicao-notas":
                    servirJsonDistribuicaoNotas(request, response, daoFactory);
                    break;

                case "/api/relatorios/evolucao-bimestral":
                    servirJsonEvolucaoBimestral(request, response, daoFactory);
                    break;

                case "/api/relatorios/aluno/notas-por-avaliacao":
                    servirJsonNotasPorAvaliacaoAluno(request, response, session, daoFactory);
                    break;

                case "/api/relatorios/aluno/media-por-bimestre":
                    servirJsonMediaPorBimestreAluno(request, response, session, daoFactory);
                    break;
            }
        } catch (Exception e) {
            throw new ServletException("Erro no controller de relatórios.", e);
        }
    }

    private void servirJsonMedias(HttpServletRequest request, HttpServletResponse response, DAOFactory daoFactory) throws IOException, SQLException {
        String idTurmaParam = request.getParameter("id_turma");
        if (idTurmaParam == null || idTurmaParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "O parâmetro 'id_turma' é obrigatório.");
            return;
        }
        long idTurma = Long.parseLong(idTurmaParam);

        AvaliacaoDAO dao = daoFactory.getAvaliacaoDAO();
        List<RelatorioMediaAvaliacao> dadosRelatorio = dao.getMediasPorAvaliacao(idTurma);

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(dadosRelatorio);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }

    private void servirJsonDistribuicaoNotas(HttpServletRequest request, HttpServletResponse response, DAOFactory daoFactory) throws IOException, SQLException {
        String idTurmaParam = request.getParameter("id_turma");
        if (idTurmaParam == null || idTurmaParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "O parâmetro 'id_turma' é obrigatório.");
            return;
        }
        long idTurma = Long.parseLong(idTurmaParam);

        AvaliacaoDAO dao = daoFactory.getAvaliacaoDAO();
        List<RelatorioDistribuicaoNotas> dadosRelatorio = dao.getDistribuicaoNotas(idTurma);

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(dadosRelatorio);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }

    private void servirJsonEvolucaoBimestral(HttpServletRequest request, HttpServletResponse response, DAOFactory daoFactory) throws IOException, SQLException {
        String idTurmaParam = request.getParameter("id_turma");
        if (idTurmaParam == null || idTurmaParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "O parâmetro 'id_turma' é obrigatório.");
            return;
        }
        long idTurma = Long.parseLong(idTurmaParam);

        TurmaDAO dao = daoFactory.getTurmaDAO();
        List<RelatorioEvolucaoBimestral> dadosRelatorio = dao.getEvolucaoNotasBimestre(idTurma);

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(dadosRelatorio);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }

    private void servirJsonNotasPorAvaliacaoAluno(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws IOException, SQLException {
        Aluno aluno = (Aluno) session.getAttribute("usuarioLogado");
        AvaliacaoDAO dao = daoFactory.getAvaliacaoDAO();
        List<RelatorioMediaAvaliacao> dadosRelatorio = dao.getNotasPorAvaliacaoAluno(aluno.getIdUsuario());

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(dadosRelatorio);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }

    private void servirJsonMediaPorBimestreAluno(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws IOException, SQLException {
        Aluno aluno = (Aluno) session.getAttribute("usuarioLogado");
        TurmaDAO dao = daoFactory.getTurmaDAO();
        List<RelatorioEvolucaoBimestral> dadosRelatorio = dao.getMediaPorBimestreAluno(aluno.getIdUsuario());

        Gson gson = new Gson();
        String jsonResponse = gson.toJson(dadosRelatorio);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }
}
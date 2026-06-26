package controller;

import dao.*;
import model.Aluno;
import model.Disciplina;
import model.Professor;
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

@WebServlet(name = "TurmaController", urlPatterns = {
        "/turma",
        "/turma/create",
        "/turma/update",
        "/turma/delete",
        "/turma/details",
        "/turma/relatorio"
})
public class TurmaController extends HttpServlet {

    private void loadFormDependencies(HttpServletRequest request, DAOFactory daoFactory) throws SQLException {
        DisciplinaDAO disciplinaDAO = daoFactory.getDisciplinaDAO();
        ProfessorDAO professorDAO = daoFactory.getProfessorDAO();
        request.setAttribute("disciplinaList", disciplinaDAO.all());
        request.setAttribute("professorList", professorDAO.all());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String papel = (String) session.getAttribute("papel");
        String servletPath = request.getServletPath();

        if ("ALUNO".equals(papel) && !"/turma/details".equals(servletPath)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        RequestDispatcher dispatcher;

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            switch (servletPath) {
                case "/turma":
                    TurmaDAO tdao = daoFactory.getTurmaDAO();
                    List<Turma> turmaList = tdao.all();
                    request.setAttribute("turmaList", turmaList);
                    dispatcher = request.getRequestDispatcher("/view/turma/index.jsp");
                    dispatcher.forward(request, response);
                    break;
                case "/turma/create":
                    loadFormDependencies(request, daoFactory);
                    dispatcher = request.getRequestDispatcher("/view/turma/create.jsp");
                    dispatcher.forward(request, response);
                    break;
                case "/turma/update":
                    loadFormDependencies(request, daoFactory);
                    TurmaDAO tdaoUpdate = daoFactory.getTurmaDAO();
                    Long idUpdate = Long.valueOf(request.getParameter("id"));
                    Turma turmaUpdate = tdaoUpdate.read(idUpdate).orElse(null);
                    if (turmaUpdate == null) {
                        session.setAttribute("error", "Turma não encontrada.");
                        response.sendRedirect(request.getContextPath() + "/turma");
                        return;
                    }
                    request.setAttribute("turma", turmaUpdate);
                    dispatcher = request.getRequestDispatcher("/view/turma/update.jsp");
                    dispatcher.forward(request, response);
                    break;
                case "/turma/details":
                    long idTurma = Long.parseLong(request.getParameter("id"));
                    Turma turma = daoFactory.getTurmaDAO().read(idTurma).orElse(null);
                    if (turma == null) {
                        session.setAttribute("error", "Turma não encontrada.");
                        response.sendRedirect(request.getContextPath() + "/turma");
                        return;
                    }
                    InscricaoAlunoTurmaDAO iatDAO = daoFactory.getInscricaoAlunoTurmaDAO();
                    List<Aluno> alunosInscritos = iatDAO.getAlunosByTurma(idTurma);
                    List<Aluno> alunosNaoInscritos = iatDAO.getAlunosNaoInscritos(idTurma);
                    request.setAttribute("turma", turma);
                    request.setAttribute("alunosInscritos", alunosInscritos);
                    request.setAttribute("alunosNaoInscritos", alunosNaoInscritos);
                    dispatcher = request.getRequestDispatcher("/view/turma/details.jsp");
                    dispatcher.forward(request, response);
                    break;
                case "/turma/delete":
                    TurmaDAO tdaoDelete = daoFactory.getTurmaDAO();
                    tdaoDelete.delete(Long.valueOf(request.getParameter("id")));
                    session.setAttribute("success", "Turma excluída com sucesso.");
                    response.sendRedirect(request.getContextPath() + "/turma");
                    break;
                case "/turma/relatorio":
                    long idTurmaRelatorio = Long.parseLong(request.getParameter("id_turma"));
                    String tipoRelatorio = request.getParameter("tipo");

                    Turma turmaParaRelatorio = daoFactory.getTurmaDAO().read(idTurmaRelatorio).orElse(null);
                    request.setAttribute("turma", turmaParaRelatorio);

                    String paginaRelatorio;
                    if ("distribuicao".equals(tipoRelatorio)) {
                        paginaRelatorio = "/view/relatorios/relatorioDistribuicao.jsp";
                    } else if ("evolucao".equals(tipoRelatorio)) {
                        paginaRelatorio = "/view/relatorios/relatorioEvolucao.jsp";
                    } else {
                        paginaRelatorio = "/view/relatorios/relatorioTurma.jsp";
                    }
                    dispatcher = request.getRequestDispatcher(paginaRelatorio);
                    dispatcher.forward(request, response);
                    break;
            }
        } catch (SQLException | NumberFormatException e) {
            session.setAttribute("error", "Erro de banco de dados ou parâmetro inválido: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/turma");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        TurmaDAO dao;
        Turma turma = new Turma();
        turma.setNomeTurma(request.getParameter("nomeTurma"));
        turma.setAnoSemestre(request.getParameter("anoSemestre"));

        Disciplina disciplina = new Disciplina();
        disciplina.setIdDisciplina(Long.valueOf(request.getParameter("idDisciplina")));
        turma.setDisciplina(disciplina);

        Professor professor = new Professor();
        professor.setIdUsuario(Long.valueOf(request.getParameter("idProfessor")));
        turma.setProfessorResponsavel(professor);

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            dao = daoFactory.getTurmaDAO();
            if (request.getParameter("id") != null && !request.getParameter("id").isEmpty()) {
                turma.setIdTurma(Long.valueOf(request.getParameter("id")));
                dao.update(turma);
                session.setAttribute("success", "Turma atualizada com sucesso.");
            } else {
                dao.create(turma);
                session.setAttribute("success", "Turma criada com sucesso.");
            }
        } catch (SQLException e) {
            session.setAttribute("error", "Erro ao salvar turma: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/turma");
    }
}
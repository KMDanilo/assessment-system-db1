package controller;

import dao.DAOFactory;
import dao.InscricaoAlunoTurmaDAO;
import dao.TurmaDAO;
import model.Professor;
import model.Turma;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "InscricaoController", urlPatterns = {"/inscricao/create", "/inscricao/delete"})
public class InscricaoController extends HttpServlet {

    private boolean isProfessorResponsavel(Professor professor, Turma turma) {
        return professor.getIdUsuario().equals(turma.getProfessorResponsavel().getIdUsuario());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"PROFESSOR".equals(session.getAttribute("papel"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        long idTurma = Long.parseLong(request.getParameter("idTurma"));
        long idAluno = Long.parseLong(request.getParameter("idAluno"));
        Professor professorLogado = (Professor) session.getAttribute("usuarioLogado");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            TurmaDAO turmaDAO = daoFactory.getTurmaDAO();
            Turma turma = turmaDAO.read(idTurma).orElse(null);

            if (turma == null || !isProfessorResponsavel(professorLogado, turma)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
                return;
            }

            InscricaoAlunoTurmaDAO dao = daoFactory.getInscricaoAlunoTurmaDAO();
            dao.inscrever(idAluno, idTurma);
            session.setAttribute("success", "Aluno inscrito com sucesso!");
        } catch (SQLException e) {
            Logger.getLogger(InscricaoController.class.getName()).log(Level.SEVERE, "Controller", e);
            session.setAttribute("error", "Erro ao processar inscrição: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/turma/details?id=" + idTurma);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"PROFESSOR".equals(session.getAttribute("papel"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        long idTurma = Long.parseLong(request.getParameter("idTurma"));
        long idAluno = Long.parseLong(request.getParameter("idAluno"));
        Professor professorLogado = (Professor) session.getAttribute("usuarioLogado");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            TurmaDAO turmaDAO = daoFactory.getTurmaDAO();
            Turma turma = turmaDAO.read(idTurma).orElse(null);

            if (turma == null || !isProfessorResponsavel(professorLogado, turma)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
                return;
            }

            InscricaoAlunoTurmaDAO dao = daoFactory.getInscricaoAlunoTurmaDAO();
            dao.desinscrever(idAluno, idTurma);
            session.setAttribute("success", "Aluno desinscrito com sucesso!");
        } catch (SQLException e) {
            Logger.getLogger(InscricaoController.class.getName()).log(Level.SEVERE, "Controller", e);
            session.setAttribute("error", "Erro ao processar desinscrição: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/turma/details?id=" + idTurma);
    }
}
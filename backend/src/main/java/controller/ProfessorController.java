package controller;

import dao.DAOFactory;
import dao.ProfessorDAO;
import model.Professor;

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

@WebServlet(name = "ProfessorController", urlPatterns = {
        "/professor",
        "/professor/create",
        "/professor/update",
        "/professor/delete"
})
public class ProfessorController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        ProfessorDAO dao;
        RequestDispatcher dispatcher;

        switch (request.getServletPath()) {
            case "/professor":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getProfessorDAO();
                    List<Professor> professorList = dao.all();
                    request.setAttribute("professorList", professorList);
                } catch (SQLException e) {
                    session.setAttribute("error", "Erro ao listar professores: " + e.getMessage());
                }
                dispatcher = request.getRequestDispatcher("/view/professor/index.jsp");
                dispatcher.forward(request, response);
                break;

            case "/professor/create":
                dispatcher = request.getRequestDispatcher("/view/professor/create.jsp");
                dispatcher.forward(request, response);
                break;

            case "/professor/update":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getProfessorDAO();
                    Long id = Long.valueOf(request.getParameter("id"));
                    Professor professor = dao.read(id).orElse(null);
                    if (professor == null) {
                        session.setAttribute("error", "Professor não encontrado.");
                        response.sendRedirect(request.getContextPath() + "/professor");
                        return;
                    }
                    request.setAttribute("professor", professor);
                    dispatcher = request.getRequestDispatcher("/view/professor/update.jsp");
                    dispatcher.forward(request, response);
                } catch (SQLException | NumberFormatException e) {
                    session.setAttribute("error", "Erro ao buscar professor para edição: " + e.getMessage());
                    response.sendRedirect(request.getContextPath() + "/professor");
                }
                break;

            case "/professor/delete":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getProfessorDAO();
                    dao.delete(Long.valueOf(request.getParameter("id")));
                    session.setAttribute("success", "Professor excluído com sucesso.");
                } catch (SQLException | NumberFormatException e) {
                    session.setAttribute("error", "Erro ao excluir professor: " + e.getMessage());
                }
                response.sendRedirect(request.getContextPath() + "/professor");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        ProfessorDAO dao;
        Professor professor = new Professor();
        professor.setNome(request.getParameter("nome"));
        professor.setEmail(request.getParameter("email"));

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            dao = daoFactory.getProfessorDAO();
            if (request.getParameter("id") != null && !request.getParameter("id").isEmpty()) {
                professor.setIdUsuario(Long.valueOf(request.getParameter("id")));
                dao.update(professor);
                session.setAttribute("success", "Professor atualizado com sucesso.");
            } else {
                professor.setSenha(request.getParameter("senha"));
                dao.create(professor);
                session.setAttribute("success", "Professor criado com sucesso.");
            }
        } catch (SQLException e) {
            Logger.getLogger(ProfessorController.class.getName()).log(Level.SEVERE, "Controller", e);
            session.setAttribute("error", "Erro ao salvar professor: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/professor");
    }
}
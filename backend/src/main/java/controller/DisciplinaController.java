package controller;

import dao.DAOFactory;
import dao.DisciplinaDAO;
import model.Disciplina;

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

@WebServlet(name = "DisciplinaController", urlPatterns = {
        "/disciplina",
        "/disciplina/create",
        "/disciplina/update",
        "/disciplina/delete"
})
public class DisciplinaController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        DisciplinaDAO dao;
        RequestDispatcher dispatcher;

        switch (request.getServletPath()) {
            case "/disciplina":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getDisciplinaDAO();
                    List<Disciplina> disciplinaList = dao.all();
                    request.setAttribute("disciplinaList", disciplinaList);
                } catch (SQLException e) {
                    session.setAttribute("error", "Erro ao listar disciplinas: " + e.getMessage());
                }
                dispatcher = request.getRequestDispatcher("/view/disciplina/index.jsp");
                dispatcher.forward(request, response);
                break;

            case "/disciplina/create":
                dispatcher = request.getRequestDispatcher("/view/disciplina/create.jsp");
                dispatcher.forward(request, response);
                break;

            case "/disciplina/update":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getDisciplinaDAO();
                    Long id = Long.valueOf(request.getParameter("id"));
                    Disciplina disciplina = dao.read(id).orElse(null);
                    if (disciplina == null) {
                        session.setAttribute("error", "Disciplina não encontrada.");
                        response.sendRedirect(request.getContextPath() + "/disciplina");
                        return;
                    }
                    request.setAttribute("disciplina", disciplina);
                    dispatcher = request.getRequestDispatcher("/view/disciplina/update.jsp");
                    dispatcher.forward(request, response);
                } catch (SQLException | NumberFormatException e) {
                    session.setAttribute("error", "Erro ao buscar disciplina para edição: " + e.getMessage());
                    response.sendRedirect(request.getContextPath() + "/disciplina");
                }
                break;

            case "/disciplina/delete":
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getDisciplinaDAO();
                    dao.delete(Long.valueOf(request.getParameter("id")));
                    session.setAttribute("success", "Disciplina excluída com sucesso.");
                } catch (SQLException | NumberFormatException e) {
                    session.setAttribute("error", "Erro ao excluir disciplina: " + e.getMessage());
                }
                response.sendRedirect(request.getContextPath() + "/disciplina");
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

        DisciplinaDAO dao;
        Disciplina disciplina = new Disciplina();
        disciplina.setNomeDisciplina(request.getParameter("nomeDisciplina"));
        disciplina.setDescricao(request.getParameter("descricao"));
        disciplina.setQtdHorasSemestrePadrao(Integer.valueOf(request.getParameter("qtdHoras")));

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            dao = daoFactory.getDisciplinaDAO();
            if (request.getParameter("id") != null) {
                disciplina.setIdDisciplina(Long.valueOf(request.getParameter("id")));
                dao.update(disciplina);
                session.setAttribute("success", "Disciplina atualizada com sucesso.");
            } else {
                dao.create(disciplina);
                session.setAttribute("success", "Disciplina criada com sucesso.");
            }
        } catch (SQLException e) {
            Logger.getLogger(DisciplinaController.class.getName()).log(Level.SEVERE, "Controller", e);
            session.setAttribute("error", "Erro ao salvar disciplina: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/disciplina");
    }
}
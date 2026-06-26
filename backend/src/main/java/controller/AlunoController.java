package controller;

import dao.DAOFactory;
import dao.AlunoDAO;
import model.Aluno;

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

@WebServlet(name = "AlunoController", urlPatterns = {
        "/aluno",
        "/aluno/create",
        "/aluno/update",
        "/aluno/delete"
})
public class AlunoController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String servletPath = request.getServletPath();
        HttpSession session = request.getSession();

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            AlunoDAO dao = daoFactory.getAlunoDAO();
            RequestDispatcher dispatcher;

            switch (servletPath) {
                case "/aluno":
                    List<Aluno> alunoList = dao.all();
                    request.setAttribute("alunoList", alunoList);
                    dispatcher = request.getRequestDispatcher("/view/aluno/index.jsp");
                    dispatcher.forward(request, response);
                    break;

                case "/aluno/create":
                    dispatcher = request.getRequestDispatcher("/view/aluno/create.jsp");
                    dispatcher.forward(request, response);
                    break;

                case "/aluno/update":
                    long idUpdate = Long.parseLong(request.getParameter("id"));
                    Aluno alunoToUpdate = dao.read(idUpdate).orElse(null);
                    if (alunoToUpdate != null) {
                        request.setAttribute("aluno", alunoToUpdate);
                        dispatcher = request.getRequestDispatcher("/view/aluno/update.jsp");
                        dispatcher.forward(request, response);
                    } else {
                        response.sendRedirect(request.getContextPath() + "/aluno");
                    }
                    break;

                case "/aluno/delete":
                    long idDelete = Long.parseLong(request.getParameter("id"));
                    dao.delete(idDelete);
                    session.setAttribute("success", "Aluno excluído com sucesso!");
                    response.sendRedirect(request.getContextPath() + "/aluno");
                    break;
            }
        } catch (SQLException e) {
            session.setAttribute("error", "Erro de banco de dados: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/aluno");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Aluno aluno = new Aluno();
        aluno.setNome(request.getParameter("nome"));
        aluno.setEmail(request.getParameter("email"));
        aluno.setMatricula(request.getParameter("matricula"));

        String idParam = request.getParameter("id");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            AlunoDAO dao = daoFactory.getAlunoDAO();

            if (idParam == null) {
                aluno.setSenha(request.getParameter("senha"));
                dao.create(aluno);
                request.getSession().setAttribute("success", "Aluno criado com sucesso!");
            } else {
                aluno.setIdUsuario(Long.parseLong(idParam));
                dao.update(aluno);
                request.getSession().setAttribute("success", "Aluno atualizado com sucesso!");
            }

            response.sendRedirect(request.getContextPath() + "/aluno");

        } catch (SQLException e) {
            Logger.getLogger(AlunoController.class.getName()).log(Level.SEVERE, "Controller", e);
            request.getSession().setAttribute("error", "Erro ao salvar aluno: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/aluno");
        }
    }
}
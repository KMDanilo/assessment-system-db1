package controller;

import dao.DAOFactory;
import dao.UsuarioDAO;
import model.Usuario;
import dao.AlunoDAO;
import dao.ProfessorDAO;
import model.Aluno;
import model.Professor;
import java.util.Optional;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import dao.AdministradorDAO;

@WebServlet(name = "LoginController", urlPatterns = {"/login", "/logout"})
public class LoginController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String servletPath = request.getServletPath();

        System.out.println("----- doGet ATINGIDO. Rota: " + request.getServletPath() + " -----");

        if ("/logout".equals(servletPath)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                System.out.println("Logout: Sessão encontrada (" + session.getId() + "). Invalidando agora.");
                session.invalidate();
            } else {
                System.out.println("Logout: Nenhuma sessão encontrada para invalidar.");
            }
            System.out.println("Logout: Redirecionando para a página principal...");
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuarioLogado") != null) {
            request.getRequestDispatcher("/welcome.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String email = request.getParameter("email");
        String senha = request.getParameter("senha");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            UsuarioDAO usuarioDAO = daoFactory.getUsuarioDAO();
            Usuario usuario = new Usuario();
            usuario.setEmail(email);
            usuario.setSenha(senha);

            usuarioDAO.authenticate(usuario);

            long usuarioId = usuario.getIdUsuario();

            AdministradorDAO adminDAO = daoFactory.getAdministradorDAO();
            if (adminDAO.read(usuarioId).isPresent()) {
                session.setAttribute("usuarioLogado", usuario);
                session.setAttribute("papel", "ADMINISTRADOR");
            } else {
                ProfessorDAO professorDAO = daoFactory.getProfessorDAO();
                Optional<Professor> professorOpt = professorDAO.read(usuarioId);
                if (professorOpt.isPresent()) {
                    session.setAttribute("usuarioLogado", professorOpt.get());
                    session.setAttribute("papel", "PROFESSOR");
                } else {
                    AlunoDAO alunoDAO = daoFactory.getAlunoDAO();
                    Optional<Aluno> alunoOpt = alunoDAO.read(usuarioId);
                    if (alunoOpt.isPresent()) {
                        session.setAttribute("usuarioLogado", alunoOpt.get());
                        session.setAttribute("papel", "ALUNO");
                    } else {
                        throw new SecurityException("Usuário autenticado mas sem um papel válido (Aluno, Professor ou Admin).");
                    }
                }
            }
        } catch (SQLException | SecurityException ex) {
            session.setAttribute("error", ex.getMessage());
            session.removeAttribute("usuarioLogado");
            Logger.getLogger(LoginController.class.getName()).log(Level.WARNING, "Falha na autenticação: " + ex.getMessage());
        } catch (Exception ex) {
            session.setAttribute("error", "Ocorreu um erro inesperado. Tente novamente.");
            Logger.getLogger(LoginController.class.getName()).log(Level.SEVERE, "Controller", ex);
        }
        System.out.println("doPost: usuarioLogado FOI DEFINIDO na sessão " + session.getId() + " como: " + session.getAttribute("usuarioLogado"));
        request.getRequestDispatcher("/welcome.jsp").forward(request, response);
    }
}
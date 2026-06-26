package controller;

import com.google.gson.Gson;
import dao.DAOFactory;
import dao.UsuarioDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Usuario;

@WebServlet(name = "UsuarioController",
        urlPatterns = {
                "/usuario",
                "/usuario/create",
                "/usuario/update",
                "/usuario/delete",
                "/usuario/read",
                "/usuario/checkEmail"
        })
public class UsuarioController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        UsuarioDAO dao;
        Usuario usuario;
        RequestDispatcher dispatcher;

        switch (request.getServletPath()) {
            case "/usuario": {
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();
                    List<Usuario> usuarioList = dao.all();
                    request.setAttribute("usuarioList", usuarioList);
                } catch (SQLException ex) {
                    session.setAttribute("error", "Erro ao listar usuários: " + ex.getMessage());
                }
                dispatcher = request.getRequestDispatcher("/view/usuario/index.jsp");
                dispatcher.forward(request, response);
                break;
            }
            case "/usuario/create": {
                dispatcher = request.getRequestDispatcher("/view/usuario/create.jsp");
                dispatcher.forward(request, response);
                break;
            }
            case "/usuario/update": {
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();
                    Long id = Long.valueOf(request.getParameter("id"));
                    usuario = dao.read(id).orElse(null);

                    if (usuario == null) {
                        session.setAttribute("error", "Usuário não encontrado.");
                        response.sendRedirect(request.getContextPath() + "/usuario");
                        return;
                    }

                    request.setAttribute("usuario", usuario);
                    dispatcher = request.getRequestDispatcher("/view/usuario/update.jsp");
                    dispatcher.forward(request, response);

                } catch (SQLException | NumberFormatException ex) {
                    session.setAttribute("error", "Não foi possível buscar o usuário para edição: " + ex.getMessage());
                    response.sendRedirect(request.getContextPath() + "/usuario");
                }
                break;
            }
            case "/usuario/delete": {
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();
                    dao.delete(Long.valueOf(request.getParameter("id")));
                    session.setAttribute("success", "Usuário excluído com sucesso!");
                } catch (SQLException | NumberFormatException ex) {
                    session.setAttribute("error", "Erro ao excluir usuário: " + ex.getMessage());
                }
                response.sendRedirect(request.getContextPath() + "/usuario");
                break;
            }
            case "/usuario/read": {
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();
                    Long id = Long.valueOf(request.getParameter("id"));
                    usuario = dao.read(id).orElse(null);

                    Gson gson = new Gson();
                    response.getWriter().write(gson.toJson(usuario));
                } catch (SQLException | NumberFormatException ex) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("{\"error\": \"Usuário não encontrado\"}");
                }
                break;
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        UsuarioDAO dao;
        Usuario usuario = new Usuario();
        String servletPath = request.getServletPath();

        switch (servletPath) {
            case "/usuario/create":
            case "/usuario/update": {
                usuario.setNome(request.getParameter("nome"));
                usuario.setEmail(request.getParameter("email"));

                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();

                    if (servletPath.equals("/usuario/create")) {
                        usuario.setSenha(request.getParameter("senha"));
                        dao.create(usuario);
                        session.setAttribute("success", "Usuário criado com sucesso!");
                    } else {
                        usuario.setIdUsuario(Long.valueOf(request.getParameter("id")));
                        dao.update(usuario);
                        session.setAttribute("success", "Usuário atualizado com sucesso!");
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(UsuarioController.class.getName()).log(Level.SEVERE, "Controller", ex);
                    session.setAttribute("error", "Erro ao salvar usuário: " + ex.getMessage());
                } catch (Exception ex) {
                    Logger.getLogger(UsuarioController.class.getName()).log(Level.SEVERE, "Controller", ex);
                    session.setAttribute("error", "Ocorreu um erro inesperado ao salvar.");
                }
                response.sendRedirect(request.getContextPath() + "/usuario");
                break;
            }

            case "/usuario/checkEmail": {
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                String email = request.getParameter("email");
                String jsonResponse;

                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    dao = daoFactory.getUsuarioDAO();

                    if (dao.findByEmail(email).isPresent()) {
                        jsonResponse = "{\"status\": \"USADO\"}";
                    } else {
                        jsonResponse = "{\"status\": \"LIVRE\"}";
                    }
                    response.getWriter().write(jsonResponse);

                } catch (SQLException ex) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().write("{\"status\": \"ERRO\", \"message\": \"" + ex.getMessage() + "\"}");
                }
                break;
            }
        }
    }

    @Override
    public String getServletInfo() {
        return "Controller responsável pelo CRUD de Usuários.";
    }
}
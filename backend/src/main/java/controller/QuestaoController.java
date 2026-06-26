package controller;

import dao.DAOFactory;
import dao.ProfessorDAO;
import dao.QuestaoDAO;
import model.OpcaoQuestao;
import model.Professor;
import model.Questao;
import model.TipoQuestaoEnum;
import model.Usuario;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "QuestaoController", urlPatterns = {
        "/questao", "/questao/create", "/questao/update", "/questao/delete"
})
public class QuestaoController extends HttpServlet {

    private boolean isProfessor(HttpSession session) {
        return session != null && "PROFESSOR".equals(session.getAttribute("papel"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isProfessor(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        String servletPath = request.getServletPath();
        RequestDispatcher dispatcher;

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            QuestaoDAO dao = daoFactory.getQuestaoDAO();
            switch (servletPath) {
                case "/questao":
                    Professor professorLogado = (Professor) session.getAttribute("usuarioLogado");
                    request.setAttribute("questaoList", dao.findByProfessor(professorLogado.getIdUsuario()));
                    dispatcher = request.getRequestDispatcher("/view/questao/index.jsp");
                    dispatcher.forward(request, response);
                    break;

                case "/questao/create":
                    dispatcher = request.getRequestDispatcher("/view/questao/create.jsp");
                    dispatcher.forward(request, response);
                    break;

                case "/questao/update":
                    Long id = Long.valueOf(request.getParameter("id"));
                    Questao questao = dao.read(id).orElse(null);
                    Professor pLogado = (Professor) session.getAttribute("usuarioLogado");
                    if (questao == null || questao.getProfessorCriador().getIdUsuario() != pLogado.getIdUsuario()) {
                        session.setAttribute("error", "Questão não encontrada ou acesso negado.");
                        response.sendRedirect(request.getContextPath() + "/questao");
                        return;
                    }
                    request.setAttribute("questao", questao);
                    dispatcher = request.getRequestDispatcher("/view/questao/update.jsp");
                    dispatcher.forward(request, response);
                    break;
            }
        } catch (SQLException | NumberFormatException e) {
            session.setAttribute("error", "Erro de banco de dados ou parâmetro inválido: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/questao");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isProfessor(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String servletPath = request.getServletPath();

        if ("/questao/delete".equals(servletPath)) {
            try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                QuestaoDAO dao = daoFactory.getQuestaoDAO();
                dao.delete(Long.valueOf(request.getParameter("id")));
                session.setAttribute("success", "Questão excluída com sucesso.");
            } catch (SQLException | NumberFormatException e) {
                session.setAttribute("error", "Erro ao excluir questão: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/questao");
            return;
        }

        Questao questao = new Questao();
        questao.setEnunciado(request.getParameter("enunciado"));
        questao.setTipoQuestao(TipoQuestaoEnum.valueOf(request.getParameter("tipoQuestao")));

        Professor professorLogado = (Professor) session.getAttribute("usuarioLogado");
        questao.setProfessorCriador(professorLogado);

        if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA) {
            List<OpcaoQuestao> opcoes = new ArrayList<>();
            String[] textosOpcoes = request.getParameterValues("textoOpcao");
            String opcaoCorretaIndex = request.getParameter("opcaoCorreta");

            if (textosOpcoes != null) {
                for (int i = 0; i < textosOpcoes.length; i++) {
                    if (textosOpcoes[i] != null && !textosOpcoes[i].trim().isEmpty()) {
                        OpcaoQuestao opcao = new OpcaoQuestao();
                        opcao.setTextoOpcao(textosOpcoes[i]);
                        opcao.setCorreta(String.valueOf(i).equals(opcaoCorretaIndex));
                        opcoes.add(opcao);
                    }
                }
            }
            questao.setOpcoes(opcoes);
        } else {
            questao.setGabaritoDescritivo(request.getParameter("gabaritoDescritivo"));
        }

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            QuestaoDAO dao = daoFactory.getQuestaoDAO();
            if ("/questao/update".equals(servletPath)) {
                questao.setIdQuestao(Long.valueOf(request.getParameter("id")));
                dao.update(questao);
                session.setAttribute("success", "Questão atualizada com sucesso.");
            } else {
                dao.create(questao);
                session.setAttribute("success", "Questão criada com sucesso.");
            }
        } catch (SQLException e) {
            Logger.getLogger(QuestaoController.class.getName()).log(Level.SEVERE, "Controller", e);
            session.setAttribute("error", "Erro ao salvar questão: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/questao");
    }
}
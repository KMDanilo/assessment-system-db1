package controller;

import dao.BimestreDAO;
import dao.DAOFactory;
import model.Bimestre;
import model.StatusBimestreEnum;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.logging.Level;
import java.util.logging.Logger;


@WebServlet(name = "BimestreController", urlPatterns = {
        "/bimestre/create"

})
public class BimestreController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String servletPath = request.getServletPath();


        if ("/bimestre/create".equals(servletPath)) {

            String turmaIdStr = request.getParameter("turma_id");


            request.setAttribute("turmaId", turmaIdStr);


            RequestDispatcher dispatcher = request.getRequestDispatcher("/view/bimestre/create.jsp");
            dispatcher.forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String servletPath = request.getServletPath();

        if ("/bimestre/create".equals(servletPath)) {

            long turmaId = Long.parseLong(request.getParameter("turma_id"));
            int numeroBimestre = Integer.parseInt(request.getParameter("numero_bimestre"));
            String statusStr = request.getParameter("status");


            Bimestre bimestre = new Bimestre();
            bimestre.setNumeroBimestre(numeroBimestre);


            bimestre.setStatus(StatusBimestreEnum.valueOf(statusStr.toUpperCase()));



            Turma turma = new Turma();
            turma.setIdTurma(turmaId);
            bimestre.setTurma(turma);


            try {
                String dataInicioStr = request.getParameter("data_inicio");
                if (dataInicioStr != null && !dataInicioStr.isEmpty()) {
                    bimestre.setDataInicio(LocalDate.parse(dataInicioStr));
                }

                String dataFimStr = request.getParameter("data_fim");
                if (dataFimStr != null && !dataFimStr.isEmpty()) {
                    bimestre.setDataFim(LocalDate.parse(dataFimStr));
                }
            } catch (DateTimeParseException e) {
                Logger.getLogger(BimestreController.class.getName()).log(Level.SEVERE, "Formato de data inválido.", e);
                session.setAttribute("error", "Formato de data inválido. Use AAAA-MM-DD.");
                response.sendRedirect(request.getContextPath() + "/turma/details?id=" + turmaId);
                return;
            }


            try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                BimestreDAO dao = daoFactory.getBimestreDAO();
                dao.create(bimestre);
                session.setAttribute("success", "Bimestre criado com sucesso!");
            } catch (SQLException e) {
                Logger.getLogger(BimestreController.class.getName()).log(Level.SEVERE, "Controller", e);
                session.setAttribute("error", "Erro ao salvar bimestre: " + e.getMessage());
            }


            response.sendRedirect(request.getContextPath() + "/turma/details?id=" + turmaId);
        }
    }
}
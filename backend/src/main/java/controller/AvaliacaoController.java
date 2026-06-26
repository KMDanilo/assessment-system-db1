package controller;

import dao.DAOFactory;
import dao.AvaliacaoDAO;
import dao.QuestaoDAO;
import dao.RealizacaoAvaliacaoDAO;
import model.*;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


@WebServlet(name = "AvaliacaoController", urlPatterns = {
        "/avaliacao", "/avaliacao/create", "/avaliacao/update", "/avaliacao/delete", "/avaliacao/submissoes"
})
public class AvaliacaoController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String papel = (String) session.getAttribute("papel");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            if ("PROFESSOR".equals(papel)) {

                handleProfessorGet(request, response, session, daoFactory);
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            }
        } catch (Exception e) {
            Logger.getLogger(AvaliacaoController.class.getName()).log(Level.SEVERE, "EXCEÇÃO GERAL NO DOGET", e);
            session.setAttribute("error", "Ocorreu um erro inesperado ao carregar a página: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/");
        }
    }

    private void handleProfessorGet(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws Exception {
        String servletPath = request.getServletPath();
        Professor professor = (Professor) session.getAttribute("usuarioLogado");
        AvaliacaoDAO dao = daoFactory.getAvaliacaoDAO();
        RequestDispatcher dispatcher;

        switch (servletPath) {
            case "/avaliacao":
                request.setAttribute("avaliacaoList", dao.findByProfessor(professor.getIdUsuario()));
                request.getRequestDispatcher("/view/avaliacao/index.jsp").forward(request, response);
                break;

            case "/avaliacao/create":
                request.setAttribute("professorList", daoFactory.getProfessorDAO().all());
                request.setAttribute("bimestreList", daoFactory.getBimestreDAO().all());
                request.setAttribute("questoesDoProfessor", daoFactory.getQuestaoDAO().findByProfessor(professor.getIdUsuario()));
                request.getRequestDispatcher("/view/avaliacao/create.jsp").forward(request, response);
                break;

            case "/avaliacao/update":
                Long idAvaliacao = Long.parseLong(request.getParameter("id"));
                Avaliacao avaliacao = dao.read(idAvaliacao).orElseThrow(() -> new RuntimeException("Avaliação não encontrada"));
                if (avaliacao.getProfessorAplicador().getIdUsuario() != professor.getIdUsuario()) {
                    throw new SecurityException("Acesso negado.");
                }
                request.setAttribute("avaliacao", avaliacao);
                request.setAttribute("bimestreList", daoFactory.getBimestreDAO().all());
                request.setAttribute("professorList", daoFactory.getProfessorDAO().all());
                request.setAttribute("questoesDoProfessor", daoFactory.getQuestaoDAO().findByProfessor(professor.getIdUsuario()));
                request.getRequestDispatcher("/view/avaliacao/update.jsp").forward(request, response);
                break;

            case "/avaliacao/delete":
                Long idParaExcluir = Long.parseLong(request.getParameter("id"));
                dao.delete(idParaExcluir);
                session.setAttribute("success", "Avaliação excluída com sucesso.");
                response.sendRedirect(request.getContextPath() + "/avaliacao");
                break;

            case "/avaliacao/submissoes":
                long idAvaliacaoSubmissoes = Long.parseLong(request.getParameter("id_avaliacao"));

                Avaliacao avaliacaoSubmetida = dao.read(idAvaliacaoSubmissoes).orElse(null);
                request.setAttribute("avaliacao", avaliacaoSubmetida);

                RealizacaoAvaliacaoDAO rdao = daoFactory.getRealizacaoAvaliacaoDAO();
                List<RealizacaoAvaliacao> submissoesList = rdao.findByAvaliacao(idAvaliacaoSubmissoes);
                request.setAttribute("submissoesList", submissoesList);

                dispatcher = request.getRequestDispatcher("/view/avaliacao/submissoes.jsp");
                dispatcher.forward(request, response);
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String servletPath = request.getServletPath();
        String papel = (String) session.getAttribute("papel");

        try {
            if ("PROFESSOR".equals(papel)) {
                if ("/avaliacao/create".equals(servletPath)) {
                    criarOuAtualizarAvaliacao(request, response, session, false);
                } else if ("/avaliacao/update".equals(servletPath)) {
                    criarOuAtualizarAvaliacao(request, response, session, true);
                } else {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                }
            } else if ("ALUNO".equals(papel)) {
                if ("/avaliacao/submeter".equals(servletPath)) {
                    submeterAvaliacao(request, response, session);
                } else {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                }
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
        } catch (Exception e) {
            Logger.getLogger(AvaliacaoController.class.getName()).log(Level.SEVERE, "Controller POST", e);
            session.setAttribute("error", "Erro ao processar sua requisição: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/");
        }
    }

    private void criarOuAtualizarAvaliacao(HttpServletRequest request, HttpServletResponse response, HttpSession session, boolean isUpdate) throws IOException, SQLException, DateTimeParseException {
        Professor professor = (Professor) session.getAttribute("usuarioLogado");

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setTitulo(request.getParameter("titulo"));

        long idBimestre = Long.parseLong(request.getParameter("idBimestre"));
        Bimestre bimestre = new Bimestre();
        bimestre.setIdBimestre(idBimestre);
        avaliacao.setBimestre(bimestre);

        avaliacao.setProfessorAplicador(professor);

        String dataHoraStr = request.getParameter("dataHoraDisponibilizacao");
        avaliacao.setDataHoraDisponibilizacao(LocalDateTime.parse(dataHoraStr));
        avaliacao.setTempoDisponivelMinutos(Integer.parseInt(request.getParameter("tempoDisponivel")));

        List<AvaliacaoQuestao> questoesDaAvaliacao = new ArrayList<>();
        String[] idsQuestoes = request.getParameterValues("questoes");
        if (idsQuestoes != null) {
            for(String idQuestaoStr : idsQuestoes) {
                AvaliacaoQuestao aq = new AvaliacaoQuestao();
                Questao q = new Questao();
                q.setIdQuestao(Long.parseLong(idQuestaoStr));
                aq.setQuestao(q);

                String valorStr = request.getParameter("valorQuestao_" + idQuestaoStr);
                if (valorStr != null && !valorStr.trim().isEmpty()) {
                    aq.setValorQuestao(new BigDecimal(valorStr));
                } else {
                    aq.setValorQuestao(BigDecimal.ZERO);
                }

                questoesDaAvaliacao.add(aq);
            }
        }
        avaliacao.setQuestoesDaAvaliacao(questoesDaAvaliacao);

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            AvaliacaoDAO dao = daoFactory.getAvaliacaoDAO();
            if (isUpdate) {
                long idAvaliacao = Long.parseLong(request.getParameter("idAvaliacao"));
                avaliacao.setIdAvaliacao(idAvaliacao);
                dao.update(avaliacao);
                session.setAttribute("success", "Avaliação atualizada com sucesso!");
            } else {
                dao.create(avaliacao);
                session.setAttribute("success", "Avaliação criada com sucesso!");
            }
            response.sendRedirect(request.getContextPath() + "/avaliacao");
        }
    }

    private void submeterAvaliacao(HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException, SQLException {
        long idRealizacao = Long.parseLong(request.getParameter("idRealizacao"));
        long idAvaliacao = Long.parseLong(request.getParameter("idAvaliacao"));

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {
            List<Questao> questoesDaProva = daoFactory.getQuestaoDAO().findByAvaliacaoId(idAvaliacao);
            List<RespostaAluno> respostas = new ArrayList<>();

            for (Questao questao : questoesDaProva) {
                String paramName = "resposta_q_" + questao.getIdQuestao();
                String respostaRecebida = request.getParameter(paramName);

                if (respostaRecebida != null && !respostaRecebida.trim().isEmpty()) {
                    RespostaAluno resposta = new RespostaAluno();
                    RealizacaoAvaliacao realizacao = new RealizacaoAvaliacao();
                    realizacao.setIdRealizacao(idRealizacao);

                    resposta.setRealizacao(realizacao);
                    resposta.setQuestao(questao);

                    if (questao.getTipoQuestao() == TipoQuestaoEnum.OBJETIVA) {
                        OpcaoQuestao opcao = new OpcaoQuestao();
                        opcao.setIdOpcao(Long.parseLong(respostaRecebida));
                        resposta.setOpcaoEscolhida(opcao);
                    } else {
                        resposta.setTextoResposta(respostaRecebida);
                    }
                    respostas.add(resposta);
                }
            }

            daoFactory.getRespostaAlunoDAO().salvarRespostas(respostas);
            daoFactory.getRealizacaoAvaliacaoDAO().finalizar(idRealizacao, null, StatusRealizacaoEnum.CONCLUIDA);

            session.setAttribute("success", "Avaliação enviada com sucesso!");
            response.sendRedirect(request.getContextPath() + "/");
        }
    }
}
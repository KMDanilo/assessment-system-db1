package controller;

import dao.*;
import model.*;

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
import java.util.Map;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@WebServlet(name = "ProvaController", urlPatterns = {"/aluno/provas", "/prova/corrigir", "/prova/salvar-correcao"})
public class ProvaController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }


        String servletPath = request.getServletPath();
        String papel = (String) session.getAttribute("papel");

        try (DAOFactory daoFactory = DAOFactory.getInstance()) {

            if ("/aluno/provas".equals(servletPath) && "ALUNO".equals(papel)) {
                String idRealizacaoParam = request.getParameter("idRealizacao");
                if (idRealizacaoParam == null || idRealizacaoParam.isEmpty()) {
                    exibirListaDeProvas(request, response, session, daoFactory);
                } else {
                    exibirProvaParaRealizar(request, response, session, daoFactory);
                }


            } else if ("/prova/corrigir".equals(servletPath) && "PROFESSOR".equals(papel)) {
                exibirProvaParaCorrigir(request, response, session, daoFactory);

            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            }
        } catch (Exception e) {
            throw new ServletException("Erro fatal no fluxo de prova.", e);
        }
    }

    private void exibirProvaParaCorrigir(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws Exception {
        long idRealizacao = Long.parseLong(request.getParameter("id_realizacao"));

        RealizacaoAvaliacaoDAO rDao = daoFactory.getRealizacaoAvaliacaoDAO();
        RealizacaoAvaliacao realizacao = rDao.read(idRealizacao).orElseThrow(() -> new RuntimeException("Realização da prova não encontrada."));
        request.setAttribute("realizacao", realizacao);

        RespostaAlunoDAO respostaDAO = daoFactory.getRespostaAlunoDAO();
        List<RespostaAluno> respostas = respostaDAO.findByRealizacao(idRealizacao);

        Map<Long, RespostaAluno> respostasMap = respostas.stream()
                .collect(Collectors.toMap(r -> r.getQuestao().getIdQuestao(), r -> r));
        request.setAttribute("respostasMap", respostasMap);

        QuestaoDAO questaoDAO = daoFactory.getQuestaoDAO();
        List<Questao> questoes = questaoDAO.findByAvaliacaoId(realizacao.getAvaliacao().getIdAvaliacao());
        request.setAttribute("questoesDaProva", questoes);

        request.getRequestDispatcher("/view/prova/corrigir.jsp").forward(request, response);
    }



    private void exibirListaDeProvas(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws SQLException, ServletException, IOException {
        Aluno aluno = (Aluno) session.getAttribute("usuarioLogado");
        RealizacaoAvaliacaoDAO dao = daoFactory.getRealizacaoAvaliacaoDAO();
        request.setAttribute("avaliacoesDisponiveis", dao.findDisponiveisByAluno(aluno.getIdUsuario()));
        request.getRequestDispatcher("/view/aluno/lista_provas.jsp").forward(request, response);
    }

    private void exibirProvaParaRealizar(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws SQLException, ServletException, IOException {
        Aluno aluno = (Aluno) session.getAttribute("usuarioLogado");
        long idRealizacao = Long.parseLong(request.getParameter("idRealizacao"));

        RealizacaoAvaliacaoDAO rDao = daoFactory.getRealizacaoAvaliacaoDAO();
        RealizacaoAvaliacao realizacao = rDao.read(idRealizacao).orElseThrow(() -> new RuntimeException("Prova não encontrada."));

        if (realizacao.getAluno().getIdUsuario() != aluno.getIdUsuario()) {
            throw new SecurityException("Acesso negado.");
        }

        if (realizacao.getStatusRealizacao() == StatusRealizacaoEnum.NAO_INICIADA) {
            rDao.marcarComoIniciada(idRealizacao);
            realizacao = rDao.read(idRealizacao).get();
        }

        QuestaoDAO qDao = daoFactory.getQuestaoDAO();
        request.setAttribute("realizacao", realizacao);
        request.setAttribute("questoes", qDao.findByAvaliacaoId(realizacao.getAvaliacao().getIdAvaliacao()));
        request.getRequestDispatcher("/view/aluno/pagina_da_prova.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso negado.");
            return;
        }

        String servletPath = request.getServletPath();
        String papel = (String) session.getAttribute("papel");

        try {

            if ("/aluno/provas".equals(servletPath) && "ALUNO".equals(papel)) {
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    submeterAvaliacao(request, response, session, daoFactory);
                }


            } else if ("/prova/salvar-correcao".equals(servletPath) && "PROFESSOR".equals(papel)) {
                try (DAOFactory daoFactory = DAOFactory.getInstance()) {
                    salvarCorrecao(request, response, session, daoFactory);
                }
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Ação não permitida.");
            }
        } catch (Exception e) {
            throw new ServletException("Erro ao processar a requisição POST da prova.", e);
        }
    }

    private void salvarCorrecao(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws SQLException, IOException {
        long idRealizacao = Long.parseLong(request.getParameter("id_realizacao"));

        RespostaAlunoDAO respostaDAO = daoFactory.getRespostaAlunoDAO();
        RealizacaoAvaliacaoDAO realizacaoDAO = daoFactory.getRealizacaoAvaliacaoDAO();


        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            if (entry.getKey().startsWith("nota_q_")) {
                long idQuestao = Long.parseLong(entry.getKey().substring(7));
                BigDecimal nota = new BigDecimal(entry.getValue()[0]);

                respostaDAO.updateNota(idRealizacao, idQuestao, nota);
            }
        }


        BigDecimal notaFinal = respostaDAO.getNotaTotal(idRealizacao);


        realizacaoDAO.finalizar(idRealizacao, notaFinal, StatusRealizacaoEnum.CORRIGIDA);

        session.setAttribute("success", "Correção salva com sucesso!");


        long idAvaliacao = realizacaoDAO.read(idRealizacao).get().getAvaliacao().getIdAvaliacao();
        response.sendRedirect(request.getContextPath() + "/avaliacao/submissoes?id_avaliacao=" + idAvaliacao);
    }

    private void submeterAvaliacao(HttpServletRequest request, HttpServletResponse response, HttpSession session, DAOFactory daoFactory) throws IOException, SQLException {
        long idRealizacao = Long.parseLong(request.getParameter("idRealizacao"));
        long idAvaliacao = Long.parseLong(request.getParameter("idAvaliacao"));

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

        RespostaAlunoDAO respostaDAO = daoFactory.getRespostaAlunoDAO();
        respostaDAO.salvarRespostas(respostas);

        RealizacaoAvaliacaoDAO realizacaoDAO = daoFactory.getRealizacaoAvaliacaoDAO();
        realizacaoDAO.finalizar(idRealizacao, null, StatusRealizacaoEnum.CONCLUIDA);

        session.setAttribute("success", "Avaliação enviada com sucesso!");
        response.sendRedirect(request.getContextPath() + "/");
    }
}
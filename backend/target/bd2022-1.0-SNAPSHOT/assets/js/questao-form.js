$(document).ready(function () {
    const tipoQuestaoSelect = $('#tipoQuestao');
    const secaoObjetiva = $('#secao-objetiva');
    const secaoSubjetiva = $('#secao-subjetiva');
    const btnAddOpcao = $('#btn-add-opcao');
    const opcoesContainer = $('#opcoes-container');

    if (tipoQuestaoSelect.length === 0) {
        return;
    }

    function toggleSecoes() {
        if (tipoQuestaoSelect.val() === 'OBJETIVA') {
            secaoObjetiva.show();
            secaoSubjetiva.hide();
            // Torna os inputs da seção objetiva obrigatórios
            secaoObjetiva.find('input').prop('required', true);
            // Garante que o input da seção subjetiva NÃO é obrigatório
            secaoSubjetiva.find('textarea').prop('required', false);
        } else { // SUBJETIVA
            secaoObjetiva.hide();
            secaoSubjetiva.show();
            // Garante que os inputs da seção objetiva NÃO são obrigatórios quando escondidos
            secaoObjetiva.find('input').prop('required', false);
            // Deixa o gabarito subjetivo como opcional
            secaoSubjetiva.find('textarea').prop('required', false);
        }
    }

    function addOpcao() {
        const totalOpcoes = opcoesContainer.find('.input-group').length;
        const novaOpcaoHtml = `
            <div class="input-group" style="margin-bottom: 10px;">
                <span class="input-group-addon">
                    <input type="radio" name="opcaoCorreta" value="${totalOpcoes}" required>
                </span>
                <input type="text" class="form-control" name="textoOpcao" placeholder="Texto da nova opção" required>
            </div>
        `;
        opcoesContainer.append(novaOpcaoHtml);
    }

    tipoQuestaoSelect.on('change', toggleSecoes);
    btnAddOpcao.on('click', addOpcao);

    toggleSecoes();

    if (opcoesContainer.children().length === 0 && tipoQuestaoSelect.val() === 'OBJETIVA') {
        addOpcao();
        addOpcao();
    }
});
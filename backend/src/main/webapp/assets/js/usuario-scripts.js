$(function() {
    function setupDeleteUsuarioModal(e) {
        e.preventDefault();
        var deleteUrl = $(this).data('href');
        $('.link_confirmacao_excluir_usuario').attr('href', deleteUrl);
        $('.modal_excluir_usuario').modal('show');
    }

    $(document).on('click', '.link_excluir_usuario', setupDeleteUsuarioModal);

    $("*[data-toggle='tooltip']").tooltip({
        'container': 'body'
    });
});


function isEmpty(someObj){
    if(someObj === undefined || someObj === null){
        return true;
    }else if(typeof someObj === "string" && $.trim(someObj) === ""){
        return true;
    }else return !!(typeof someObj === "number" && someObj === 0);
}

$.url = function (url) {
    var baseUrl = $('base').attr('href');
    if (isEmpty(baseUrl)) {
        return window.location.protocol + "//" + window.location.host + url;
    } else {
        return baseUrl + url.substr(1);
    }
};

function setupDeleteUsuarioModal(e) {
    e.preventDefault();
    $('.link_confirmacao_excluir_usuario').attr('href', $(this).data('href'));
    $('.modal_excluir_usuario').modal();
}

function readUsuario(e) {
    e.preventDefault();
    $.get($(this).data('href'), function (data) {
        var usuario = (typeof data === "string") ? JSON.parse(data) : data;
        var $modal = $('.modal-visualizar-usuario');
        $modal.find('.p_id').html('<strong>ID: </strong>' + usuario.idUsuario);
        $modal.find(".p_email").html('<strong>Email: </strong>' + usuario.email);
        $modal.find('.p_nome').html('<strong>Nome: </strong>' + usuario.nome);
        $modal.find('.p_nascimento').html('');
        $modal.find('.usuario-img').hide();
        $modal.modal();
    }).fail(function() {
        alert("Não foi possível carregar os dados do usuário.");
    });
}

function deleteUsuarios(e) {
    e.preventDefault();
    $('.form_excluir_usuarios').submit();
}

$(document).on('focusout', '.password-input,.password-confirm', function(e) {
    var $form = $(this).closest("form");
    var $password = $form.find(".password-input");
    var $passwordConfirm = $form.find(".password-confirm");

    if ($password.val().trim() === '') {
        return false;
    }

    if ($password.val() !== $passwordConfirm.val()) {
        $passwordConfirm.closest('.form-group').addClass('has-error');
        $password.closest('.form-group').addClass('has-error');
        $passwordConfirm.next('p.help-block').html('<strong>Erro</strong>: as senhas não coincidem!');
        $form.find("button,input[type='submit']").prop('disabled', true);
    } else {
        $passwordConfirm.closest('.form-group').removeClass('has-error').addClass('has-success');
        $password.closest('.form-group').removeClass('has-error').addClass('has-success');
        $passwordConfirm.next('p.help-block').html('');
        $form.find("button,input[type='submit']").prop('disabled', false);
    }
});

function checkEmail(e) {
    var $input = $(this);
    if ($input.val() === $input.data('original-value')) {
        return;
    }

    $.post($.url("/usuario/checkEmail"), { email: $input.val() }, function(data) {
        var $formGroup = $input.closest(".form-group");
        if (data.status === "USADO") {
            $formGroup.addClass("has-error");
            $input.next("p.help-block").html("O e-mail escolhido já está em uso. Por favor, tente outro.");
            $formGroup.closest("form").find("button,input[type='submit']").prop('disabled', true);
        } else {
            $formGroup.removeClass("has-error");
            $input.next("p.help-block").html("");
            $formGroup.closest("form").find("button,input[type='submit']").prop('disabled', false);
        }
    });
}

$(document).ready(function () {
    $(document).on('click', '.link_excluir_usuario', setupDeleteUsuarioModal);
    $(document).on('click', '.link_visualizar_usuario', readUsuario);
    $(document).on('click', '.button_confirmacao_excluir_usuarios', deleteUsuarios);
    $(document).on('focusout', '#usuario-email', checkEmail);

    $("*[data-toggle='tooltip']").tooltip({
        'container': 'body'
    });
});
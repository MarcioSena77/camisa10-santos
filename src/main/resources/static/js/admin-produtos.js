// Modo "Excluir Produto": mostra a caixinha no canto direito de cada produto e o botao final
var grade = document.getElementById('gradeAdmin');
var barra = document.getElementById('barraExcluir');
var btnModo = document.getElementById('btnModoExcluir');
var modoExcluir = false;

function definirModo(ativo) {
    modoExcluir = ativo;
    grade.classList.toggle('modo-excluir', ativo);
    barra.hidden = !ativo;
    if (!ativo) {
        grade.querySelectorAll('input[type=checkbox]').forEach(function (c) { c.checked = false; });
    }
}

btnModo.addEventListener('click', function () { definirModo(!modoExcluir); });
document.getElementById('btnCancelarExclusao').addEventListener('click', function () { definirModo(false); });

// Fora do modo exclusao, clicar no produto abre a edicao. No modo exclusao, marca/desmarca o X.
grade.querySelectorAll('.cartao-admin').forEach(function (cartao) {
    cartao.addEventListener('click', function (e) {
        var caixa = cartao.querySelector('input[type=checkbox]');
        if (!modoExcluir) {
            window.location.href = cartao.dataset.href;
            return;
        }
        if (e.target.closest('.caixinha')) return; // o proprio label ja alterna a caixa
        caixa.checked = !caixa.checked;
    });
});

document.getElementById('formExcluir').addEventListener('submit', function (e) {
    var marcados = grade.querySelectorAll('input:checked').length;
    if (marcados === 0 || !confirm('Excluir ' + marcados + ' produto(s) selecionado(s)? Essa ação não pode ser desfeita.')) {
        e.preventDefault();
    }
});

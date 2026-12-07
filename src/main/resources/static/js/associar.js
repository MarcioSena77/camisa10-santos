// Mascaras simples de CPF e telefone (o servidor valida de novo)
document.querySelectorAll('[data-mascara]').forEach(function (campo) {
    campo.addEventListener('input', function () {
        var n = campo.value.replace(/\D/g, '');
        if (campo.dataset.mascara === 'cpf') {
            n = n.slice(0, 11);
            campo.value = n.replace(/(\d{3})(\d)/, '$1.$2').replace(/(\d{3})(\d)/, '$1.$2').replace(/(\d{3})(\d{1,2})$/, '$1-$2');
        } else {
            n = n.slice(0, 11);
            campo.value = n.replace(/^(\d{2})(\d)/, '($1) $2').replace(/(\d{5})(\d{1,4})$/, '$1-$2');
        }
    });
});

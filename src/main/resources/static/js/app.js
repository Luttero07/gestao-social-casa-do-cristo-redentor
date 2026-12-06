/* Interações leves da interface (sem bibliotecas externas). */
document.addEventListener('DOMContentLoaded', () => {

    // Move o foco para a primeira mensagem (sucesso/erro), anunciando-a a leitores de tela.
    const alerta = document.querySelector('[data-foco-inicial]');
    if (alerta) {
        alerta.focus();
    }

    // Máscara de telefone: (11) 91234-5678 ou (11) 1234-5678
    document.querySelectorAll('[data-mascara="telefone"]').forEach((campo) => {
        const formatar = (valor) => {
            const d = valor.replace(/\D/g, '').slice(0, 11);
            if (d.length <= 2) return d.length ? `(${d}` : '';
            if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
            if (d.length <= 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;
            return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
        };
        campo.value = formatar(campo.value);
        campo.addEventListener('input', () => { campo.value = formatar(campo.value); });
    });

    // Filtro por nome na lista de beneficiários (registro de frequência)
    const normalizar = (t) => t.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().trim();
    document.querySelectorAll('[data-filtra]').forEach((filtro) => {
        const lista = document.getElementById(filtro.dataset.filtra);
        const contagem = document.querySelector('[data-contagem-filtro]');
        if (!lista) return;
        filtro.addEventListener('input', () => {
            const termo = normalizar(filtro.value);
            let visiveis = 0;
            Array.from(lista.options).forEach((opcao) => {
                const mostrar = !termo || normalizar(opcao.text).includes(termo);
                opcao.hidden = !mostrar;
                if (mostrar) visiveis++;
            });
            if (contagem) {
                contagem.textContent = termo ? `${visiveis} beneficiário(s) encontrado(s).` : '';
            }
        });
    });

    // Ao escolher o beneficiário, sugere o projeto dele
    const beneficiario = document.getElementById('beneficiarioId');
    const projeto = document.getElementById('projetoId');
    if (beneficiario && projeto && beneficiario.tagName === 'SELECT' && beneficiario.size > 1) {
        beneficiario.addEventListener('change', () => {
            const opcao = beneficiario.selectedOptions[0];
            if (opcao && opcao.dataset.projeto) {
                projeto.value = opcao.dataset.projeto;
            }
        });
    }

    // Confirmação antes de ações de inativar/reativar
    document.querySelectorAll('form[data-confirmar]').forEach((form) => {
        form.addEventListener('submit', (evento) => {
            if (!window.confirm(form.dataset.confirmar)) {
                evento.preventDefault();
            }
        });
    });

    // Barras de progresso (largura definida via JS para respeitar a política de segurança de conteúdo)
    document.querySelectorAll('[data-largura]').forEach((barra) => {
        const valor = Math.max(0, Math.min(100, Number(barra.dataset.largura) || 0));
        barra.style.width = `${valor}%`;
    });
});

/*
 * Preferências de acessibilidade: tamanho do texto e alto contraste.
 * Ficam salvas no navegador (localStorage) e valem para todas as telas.
 * Este arquivo é carregado no <head> sem "defer" para aplicar a preferência
 * antes da página ser exibida (evita "piscar" no tamanho/cor padrão).
 */
(function () {
    'use strict';

    var NIVEIS = [100, 112.5, 125, 150, 175, 200];  // % do tamanho base (até 200%, WCAG 1.4.4)
    var CHAVE_FONTE = 'acess.fonte';
    var CHAVE_CONTRASTE = 'acess.contraste';
    var raiz = document.documentElement;

    function ler(chave) {
        try { return localStorage.getItem(chave); } catch (e) { return null; }
    }
    function gravar(chave, valor) {
        try { localStorage.setItem(chave, valor); } catch (e) { /* navegação privada: apenas não salva */ }
    }

    var nivel = Math.max(0, Math.min(NIVEIS.length - 1, parseInt(ler(CHAVE_FONTE) || '0', 10) || 0));
    var contraste = ler(CHAVE_CONTRASTE) === '1';

    function aplicar() {
        raiz.style.fontSize = NIVEIS[nivel] + '%';
        raiz.classList.toggle('alto-contraste', contraste);
    }
    aplicar();

    document.addEventListener('DOMContentLoaded', function () {
        var status = document.querySelector('[data-acess-status]');
        var botaoContraste = document.querySelector('[data-acess="contraste"]');

        function atualizarBotoes() {
            if (botaoContraste) botaoContraste.setAttribute('aria-pressed', String(contraste));
            var menos = document.querySelector('[data-acess="diminuir"]');
            var mais = document.querySelector('[data-acess="aumentar"]');
            if (menos) menos.disabled = nivel === 0;
            if (mais) mais.disabled = nivel === NIVEIS.length - 1;
        }

        function anunciar(texto) {
            if (status) status.textContent = texto;
        }

        document.querySelectorAll('[data-acess]').forEach(function (botao) {
            botao.addEventListener('click', function () {
                var acao = botao.getAttribute('data-acess');
                if (acao === 'aumentar' && nivel < NIVEIS.length - 1) nivel++;
                if (acao === 'diminuir' && nivel > 0) nivel--;
                if (acao === 'padrao') nivel = 0;
                if (acao === 'contraste') contraste = !contraste;
                gravar(CHAVE_FONTE, String(nivel));
                gravar(CHAVE_CONTRASTE, contraste ? '1' : '0');
                aplicar();
                atualizarBotoes();
                anunciar(acao === 'contraste'
                    ? (contraste ? 'Alto contraste ativado.' : 'Alto contraste desativado.')
                    : 'Tamanho do texto: ' + NIVEIS[nivel] + ' por cento.');
            });
        });
        atualizarBotoes();
    });
})();

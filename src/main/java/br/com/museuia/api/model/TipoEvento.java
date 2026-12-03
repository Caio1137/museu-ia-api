package br.com.museuia.api.model;

/**
 * Tipos de interação registrados pelo jogo. Cada valor corresponde a uma ação do visitante
 * que interessa ao Analytics (o que foi acessado, aberto, respondido e concluído).
 */
public enum TipoEvento {
    /** O visitante abriu o jogo e uma sessão começou. */
    SESSAO_INICIADA,
    /** Uma tela de apoio foi visitada (tutorial, fontes, painel). */
    TELA_VISITADA,
    /** O visitante entrou na sala de uma era (período histórico). */
    ERA_ACESSADA,
    /** Uma ficha de conteúdo do museu foi aberta. */
    FICHA_ABERTA,
    /** Um desafio (quiz, minijogo, linha do tempo) começou. */
    DESAFIO_INICIADO,
    /** Uma resposta foi enviada; leva o resultado (correta) e a pontuação. */
    RESPOSTA_ENVIADA,
    /** O visitante pediu uma dica. */
    DICA_USADA,
    /** Um desafio terminou. */
    DESAFIO_CONCLUIDO,
    /** O desafio final terminou e o jogo foi concluído. */
    JOGO_CONCLUIDO
}

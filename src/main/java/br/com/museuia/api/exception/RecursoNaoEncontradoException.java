package br.com.museuia.api.exception;

/** Lançada quando uma sessão ou interação pedida não existe. Vira HTTP 404. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

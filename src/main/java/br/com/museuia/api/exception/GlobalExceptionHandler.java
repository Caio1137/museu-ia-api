package br.com.museuia.api.exception;

import br.com.museuia.api.dto.ErroResponse;
import br.com.museuia.api.dto.ErroResponse.CampoInvalido;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// todas as exceções viram o mesmo formato de erro (ErroResponse)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> corpoInvalido(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<CampoInvalido> campos = ex.getBindingResult().getAllErrors().stream()
            .map(erro -> new CampoInvalido(
                erro instanceof FieldError fe ? fe.getField() : erro.getObjectName(),
                erro.getDefaultMessage()))
            .toList();
        return responder(HttpStatus.BAD_REQUEST, "Dados inválidos na requisição", req, campos);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErroResponse> parametroInvalido(HandlerMethodValidationException ex, HttpServletRequest req) {
        List<CampoInvalido> campos = ex.getParameterValidationResults().stream()
            .flatMap(resultado -> resultado.getResolvableErrors().stream()
                .map(erro -> new CampoInvalido(resultado.getMethodParameter().getParameterName(), erro.getDefaultMessage())))
            .toList();
        return responder(HttpStatus.BAD_REQUEST, "Parâmetros inválidos na requisição", req, campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonIlegivel(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST,
            "Corpo da requisição inválido: confira o formato do JSON, as datas (ISO-8601) e os valores de tipoEvento e eixo",
            req, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Parâmetro com formato inválido", req,
            List.of(new CampoInvalido(ex.getName(), "valor '" + ex.getValue() + "' não é aceito")));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), req, List.of());
    }

    // erros do próprio Spring mantêm o status; o resto vira 500 sem mostrar detalhes
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> erroGeral(Exception ex, HttpServletRequest req) {
        if (ex instanceof ErrorResponse erroSpring) {
            HttpStatusCode status = erroSpring.getStatusCode();
            return responder(status, erroSpring.getBody().getDetail(), req, List.of());
        }
        log.error("Erro inesperado em {}", req.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor", req, List.of());
    }

    private ResponseEntity<ErroResponse> responder(HttpStatusCode status, String mensagem, HttpServletRequest req,
                                                   List<CampoInvalido> campos) {
        String nome = status instanceof HttpStatus http ? http.getReasonPhrase() : String.valueOf(status.value());
        ErroResponse corpo = new ErroResponse(Instant.now(clock), status.value(), nome, mensagem, req.getRequestURI(), campos);
        return ResponseEntity.status(status).body(corpo);
    }
}

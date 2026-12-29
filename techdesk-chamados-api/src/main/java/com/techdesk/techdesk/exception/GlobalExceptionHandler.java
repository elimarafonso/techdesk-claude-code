package com.techdesk.techdesk.exception;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.techdesk.techdesk.categorias.exception.CategoriaJaExisteException;
import com.techdesk.techdesk.categorias.exception.CategoriaNaoEncontradaException;
import com.techdesk.techdesk.categorias.exception.CategoriaPossuiChamadosException;
import com.techdesk.techdesk.chamados.entity.StatusChamado;
import com.techdesk.techdesk.chamados.exception.ChamadoNaoEncontradoException;
import com.techdesk.techdesk.chamados.exception.StatusChamadoNaoExisteException;
import com.techdesk.techdesk.usuarios.exception.LoginJaCadastradoException;
import com.techdesk.techdesk.usuarios.exception.SenhaMuitoLongaException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidacao(MethodArgumentNotValidException ex) {
		// Junta todos os erros de campo (ex: "titulo: não pode estar vazio") numa única
		// mensagem
		String mensagem = ex.getBindingResult().getFieldErrors().stream()
				.map(this::descreverErro).collect(Collectors.joining(", "));
		return dadosInvalidos(mensagem);
	}

	// Corpo em lista, como no lote: a mensagem inclui a posição do item. Ex: "[1].titulo: ..."
	@ExceptionHandler(HandlerMethodValidationException.class)
	public ProblemDetail handleValidacaoDeLista(HandlerMethodValidationException ex) {
		String mensagem = ex.getParameterValidationResults().stream()
				.flatMap(this::descreverErros).collect(Collectors.joining(", "));
		return dadosInvalidos(mensagem);
	}

	@ExceptionHandler(SenhaMuitoLongaException.class)
	public ProblemDetail senhaMuitoLonga(SenhaMuitoLongaException ex) {
		return dadosInvalidos(ex.getMessage());
	}

	// Parâmetro da URL que não converte para o tipo esperado (enum ou número).
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

		problem.setTitle("Parâmetro inválido");
		problem.setDetail("Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue());
		if (ex.getRequiredType() != null && ex.getRequiredType().isEnum()) {
			informarValoresAceitos(problem, ex.getRequiredType().getEnumConstants());
		}

		return problem;
	}

	@ExceptionHandler(LoginJaCadastradoException.class)
	public ProblemDetail loginJaCadastrado(LoginJaCadastradoException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

		problem.setTitle("Login já cadastrado");
		problem.setDetail(ex.getMessage());

		return problem;
	}

	@ExceptionHandler(CategoriaNaoEncontradaException.class)
	public ProblemDetail categoriaNaoEncontrada(CategoriaNaoEncontradaException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

		problem.setTitle("Categoria não encontrada");
		problem.setDetail(ex.getMessage());
		if (ex.getId() != null) {
			problem.setProperty("categoriaId", ex.getId());
		}

		return problem;
	}

	@ExceptionHandler(ChamadoNaoEncontradoException.class)
	public ProblemDetail chamadoNaoEncontrado(ChamadoNaoEncontradoException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);

		problem.setTitle("Chamando NOT FOUND");
		problem.setDetail(ex.getMessage());

		return problem;
	}

	@ExceptionHandler(CategoriaJaExisteException.class)
	public ProblemDetail categoriaJaExisteException(CategoriaJaExisteException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

		problem.setTitle("já existe esta categoria");
		problem.setDetail(ex.getMessage());

		return problem;
	}

	@ExceptionHandler(CategoriaPossuiChamadosException.class)
	public ProblemDetail categoriaPossuiChamadosException(CategoriaPossuiChamadosException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);

		problem.setTitle("Existem chamados para esta categoria.");
		problem.setDetail(ex.getMessage());

		return problem;
	}

	@ExceptionHandler(StatusChamadoNaoExisteException.class)
	public ProblemDetail statusChamadoNaoExisteException(StatusChamadoNaoExisteException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

		problem.setTitle("Status Invalido.");
		problem.setDetail(ex.getMessage());
		informarValoresAceitos(problem, StatusChamado.values());

		return problem;
	}

	// Mensagem fixa: não pode revelar se o erro foi no login ou na senha.
	@ExceptionHandler(BadCredentialsException.class)
	public ProblemDetail credenciaisInvalidas(BadCredentialsException ex) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);

		problem.setTitle("Credenciais inválidas");
		problem.setDetail("Login ou senha inválidos.");

		return problem;
	}

	// Captura qualquer outra exceção não prevista — rede de segurança final,
	// evita vazar stack trace interna para quem consome a API.
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErroResponseDTO> handleGenerico(Exception ex) {
		ErroResponseDTO erro = new ErroResponseDTO("Erro interno inesperado.", 500, LocalDateTime.now());
		return ResponseEntity.internalServerError().body(erro);
	}

	private ProblemDetail dadosInvalidos(String mensagem) {

		ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

		problem.setTitle("Dados inválidos");
		problem.setDetail(mensagem);

		return problem;
	}

	private Stream<String> descreverErros(ParameterValidationResult resultado) {
		String posicao = resultado.getContainerIndex() == null ? "" : "[" + resultado.getContainerIndex() + "]";
		if (resultado instanceof ParameterErrors erros) {
			return erros.getFieldErrors().stream().map(erro -> posicao + "." + descreverErro(erro));
		}
		return resultado.getResolvableErrors().stream().map(erro -> posicao + ": " + erro.getDefaultMessage());
	}

	private String descreverErro(FieldError erro) {
		return erro.getField() + ": " + erro.getDefaultMessage();
	}

	private void informarValoresAceitos(ProblemDetail problem, Object[] valores) {
		List<String> aceitos = Arrays.stream(valores).map(Object::toString).toList();
		problem.setDetail(problem.getDetail() + ". Valores aceitos: " + String.join(", ", aceitos));
		problem.setProperty("valoresAceitos", aceitos);
	}
}
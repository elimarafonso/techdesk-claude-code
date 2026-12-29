package com.techdesk.techdesk.usuarios.exception;

public class LoginJaCadastradoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public LoginJaCadastradoException(String login) {
		super("Já existe um usuário com o login: " + login);
	}

}

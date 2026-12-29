package com.techdesk.techdesk.usuarios.exception;

public class SenhaMuitoLongaException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public SenhaMuitoLongaException(int maximoBytes) {
		super("senha: deve ter no máximo " + maximoBytes + " bytes");
	}

}

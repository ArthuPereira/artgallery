package artgallery.model;

import artgallery.exception.NotaInvalidaException;

public class Avaliacao {
	
	private final String usuario;
	private int nota;
	private final String comentario;
	
	public Avaliacao(String usuario, int nota, String comentario) {
		if (nota < 0 || nota > 10) {
			throw new NotaInvalidaException("A nota deve estar obrigatoriamente entre 0 e 10. Valor informado: " + this.nota);
		}

		this.usuario = usuario;
		this.nota = nota;
		this.comentario = comentario;
	}

	public String getUsuario() {
		return this.usuario;
	}

	public int getNota() {
		return this.nota;
	}

	public String getComentario() {
		return this.comentario;
	}

}

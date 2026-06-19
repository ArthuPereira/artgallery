package artgallery.model;

import java.util.Vector;

public abstract class Obra {

	private final String titulo;
	private final String autor;
	private boolean ativa;
	private final Vector<Avaliacao> avaliacoes;

	public Obra(String titulo, String autor) {
		this.titulo = titulo;
		this.autor = autor;
		this.ativa = true;
		this.avaliacoes = new Vector<>();
	}

	public String getTitulo() {
		return this.titulo;
	}

	public String getAutor() {
		return this.autor;
	}

	public boolean isAtiva() {
		return this.ativa;
	}

	public void setAtiva(boolean ativa) {
		this.ativa = ativa;
	}

	public void adicionarAvaliacao(Avaliacao avaliacao) {
		if (avaliacao != null) {
			this.avaliacoes.add(avaliacao);
		}
	}

	public Vector<Avaliacao> getAvaliacoes() {
		return new Vector<>(this.avaliacoes);
	}

	public double mediaAvaliacoes() {
		if (this.avaliacoes.isEmpty()) {
			return 0.0;
		}

		int soma = 0;
		for (Avaliacao av : this.avaliacoes) {
			soma += av.getNota();
		}

		return (double) soma / this.avaliacoes.size();
	}

	public abstract String exibirDetalhes();
}

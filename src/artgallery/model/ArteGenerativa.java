package artgallery.model;

public class ArteGenerativa extends Obra {

	private final String algoritmo;
	private final long seed;
	
	public ArteGenerativa(String titulo, String autor, String algoritmo, long seed) {
		super(titulo, autor);
		this.algoritmo = algoritmo;
		this.seed = seed;
	}

	public String getAlgoritmo() {
		return this.algoritmo;
	}

	public long getSeed() {
		return this.seed;
	}

	@Override
	public String exibirDetalhes() {
		return "Título: " + getTitulo() + "\n" +
				"Autor: " + getAutor() + "\n" +
				"Tipo: Arte Generativa\n" +
				"Algoritmo: " + getAlgoritmo() + "\n" +
				"Seed: " + getSeed() + "\n";
	}

}

package artgallery.model;

public class PinturaDigital extends Obra {
	
	private final String resolucao;
	private final String softwareUtilizado;
	
	public PinturaDigital(String titulo, String autor, String resolucao, String softwareUtilizado) {
		super(titulo, autor);
		this.resolucao = resolucao;
		this.softwareUtilizado = softwareUtilizado;
	}
	
	public String getResolucao() {
		return this.resolucao;
	}

	public String getSoftwareUtilizado() {
		return this.softwareUtilizado;
	}

	@Override
	public String exibirDetalhes() {
		return "Título: " + getTitulo() + "\n" +
				"Autor: " + getAutor() + "\n" +
				"Tipo: Pintura Digital\n" +
				"Resolução: " + getResolucao() + "\n" +
				"Software: " + getSoftwareUtilizado() + "\n";
	}
}

package artgallery.model;

import artgallery.exception.ModeloComZeroPoligonosException;

public class Modelagem3D extends Obra {
	
	private final int numeroPoligonos;
	private final String engine;
	
	public Modelagem3D(String titulo, String autor, int numeroPoligonos, String engine) {
		super(titulo, autor);

		if (numeroPoligonos < 3) {
			throw new ModeloComZeroPoligonosException("Um modelo 3D deve ter pelo menos 3 polígonos(triângulo)");
		}

		this.numeroPoligonos = numeroPoligonos;
		this.engine = engine;
	}

	public int getNumeroPoligonos() {
		return this.numeroPoligonos;
	}

	public String getEngine() {
		return this.engine;
	}

	@Override
	public String exibirDetalhes() {
		return "Título: " + getTitulo() + "\n" +
				"Autor: " + getAutor() + "\n" +
				"Tipo: Modelagem 3D\n" +
				"Polígonos: " + getNumeroPoligonos() + "\n" +
				"Engine: " + getEngine() + "\n";
	}

}

package artgallery;

import java.util.Vector;

import artgallery.model.Avaliacao;
import artgallery.model.Obra;

public interface IArtGalery {
	public void publicarObra(Obra obra);
	
	public void removerObra(String titulo);
	
	public void avaliarObra(String titulo, Avaliacao avaliacao);
	
	public Vector<Obra> listarObras();
	
	public Vector<Obra> buscarPorAutor(String autor);
	
	public Vector<Obra> topObras();
	
	public Vector<Obra> obrasExpostas(String nomeExposicao);
}

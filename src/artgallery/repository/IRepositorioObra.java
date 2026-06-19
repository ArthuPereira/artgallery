package artgallery.repository;

import java.util.Vector;

import artgallery.exception.ObraJaCadastradaException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.Obra;

public interface IRepositorioObra {

	void cadastrar(Obra obra) throws ObraJaCadastradaException;

	Obra buscar(String titulo);

	void atualizar(Obra obra) throws ObraNaoEncontradaException;

	void remover(String titulo) throws ObraNaoEncontradaException;

	Vector<Obra> listar();

}

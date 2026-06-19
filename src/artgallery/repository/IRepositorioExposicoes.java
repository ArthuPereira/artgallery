package artgallery.repository;

import java.util.Vector;

import artgallery.exception.ExposicaoJaCadastradaException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.Exposicao;
import artgallery.model.Obra;

public interface IRepositorioExposicoes {

    void cadastrarExposicao(Exposicao exposicao) throws ExposicaoJaCadastradaException;

    Exposicao buscarExposicao(String nome);

    Vector<Exposicao> listarExposicoes();

    void adicionarObraNaExposicao(String nomeExposicao, Obra obra) throws ObraNaoEncontradaException;

    void removerObraDaExposicao(String nomeExposicao, String tituloObra) throws ObraNaoEncontradaException;

}

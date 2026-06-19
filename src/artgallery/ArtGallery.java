package artgallery;

import java.util.Comparator;
import java.util.Vector;

import artgallery.exception.NotaInvalidaException;
import artgallery.exception.ObraJaCadastradaException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.Avaliacao;
import artgallery.model.Exposicao;
import artgallery.model.Obra;
import artgallery.repository.IRepositorioExposicoes;
import artgallery.repository.IRepositorioObra;

public class ArtGallery implements IArtGalery {

    private final IRepositorioObra repositorioObra;
    private final IRepositorioExposicoes repositorioExposicoes;

    public ArtGallery(IRepositorioObra repositorioObra, IRepositorioExposicoes repositorioExposicoes) {
        this.repositorioObra = repositorioObra;
        this.repositorioExposicoes = repositorioExposicoes;
    }

    public Obra buscarObra(String titulo) {
        return this.repositorioObra.buscar(titulo);
    }

    public void publicarObra(Obra obra) throws ObraJaCadastradaException {
        if (obra != null) {
            repositorioObra.cadastrar(obra);
        }
    }

    public void removerObra(String titulo) throws ObraNaoEncontradaException {
        Obra obra = repositorioObra.buscar(titulo);

        if (obra == null || !obra.isAtiva()) {
            throw new ObraNaoEncontradaException("Erro: Obra inexistente ou já desativada.");
        }

        repositorioObra.remover(titulo);
    }

    public void avaliarObra(String titulo, Avaliacao avaliacao) throws ObraNaoEncontradaException, NotaInvalidaException
    {
        Obra obra = repositorioObra.buscar(titulo);

        if (obra == null || !obra.isAtiva()) {
            throw new ObraNaoEncontradaException("Erro: Obra inexistente ou inativa.");
        }

        if (avaliacao == null) {
            throw new NotaInvalidaException("Erro: Avaliação inválida.");
        }

        obra.adicionarAvaliacao(avaliacao);
        repositorioObra.atualizar(obra);
    }

    public Vector<Obra> listarObras() {
        Vector<Obra> resultado = new Vector<>();

        for (Obra o : repositorioObra.listar()) {
            if (o.isAtiva()) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public Vector<Obra> buscarPorAutor(String autor) {
        Vector<Obra> resultado = new Vector<>();

        for (Obra o : repositorioObra.listar()) {
            if (o.isAtiva() && o.getAutor().equalsIgnoreCase(autor)) {
                resultado.add(o);
            }
        }
        return resultado;
    }

    public Vector<Obra> topObras() {
        Vector<Obra> obras = listarObras();

        obras.sort(
                Comparator.comparingDouble(Obra::mediaAvaliacoes).reversed()
        );

        return obras;
    }


    public void criarExposicao(Exposicao exposicao) {
        if (exposicao != null) {
            repositorioExposicoes.cadastrarExposicao(exposicao);
        }
    }

    public Vector<Exposicao> listarExposicoes() {
        return repositorioExposicoes.listarExposicoes();
    }

    public Vector<Obra> obrasExpostas(String nomeExposicao) {
        Exposicao exposicao = repositorioExposicoes.buscarExposicao(nomeExposicao);

        if (exposicao == null) {
            return new Vector<>();
        }

        return exposicao.listarObras();
    }

    public void vincularObraAExposicao(String tituloObra, String nomeExposicao) throws ObraNaoEncontradaException
    {
        Obra obra = repositorioObra.buscar(tituloObra);

        if (obra == null || !obra.isAtiva()) {
            throw new ObraNaoEncontradaException("Erro: Obra inexistente ou inativa.");
        }

        repositorioExposicoes.adicionarObraNaExposicao(
                nomeExposicao, obra
        );
    }

    public void removerObraExposicao(String nomeExposicao, String tituloObra) throws ObraNaoEncontradaException
    {
        Obra obra = repositorioObra.buscar(tituloObra);

        if (obra == null || !obra.isAtiva()) {
            throw new ObraNaoEncontradaException("Erro: Obra inexistente ou inativa.");
        }

        repositorioExposicoes.removerObraDaExposicao(nomeExposicao, obra.getTitulo());
    }
}
package artgallery.repository;

import java.sql.*;
import java.util.Vector;

import artgallery.exception.ExposicaoJaCadastradaException;
import artgallery.exception.ObraJaVinculadaAExposicaoException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.*;

public class RepositorioExposicao implements IRepositorioExposicoes {

    private final Connection connection;

    public RepositorioExposicao(Connection connection) {
        this.connection = connection;
    }

    private Obra criarObra(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo_obra");
        String titulo = rs.getString("titulo");
        String autor = rs.getString("autor");

        Obra obra;

        if ("PINTURA".equals(tipo)) {
            obra = new PinturaDigital(titulo, autor, rs.getString("resolucao"), rs.getString("software_utilizado"));
        } else if ("3D".equals(tipo)) {
            obra = new Modelagem3D(titulo, autor, rs.getInt("numero_poligonos"), rs.getString("engine"));
        } else if ("GENERATIVA".equals(tipo)) {
            obra = new ArteGenerativa(titulo, autor, rs.getString("algoritmo"), rs.getLong("seed"));
        } else {
            throw new IllegalArgumentException("Tipo de obra desconhecido: " + tipo);
        }

        obra.setAtiva(rs.getBoolean("ativa"));
        return obra;
    }

    @Override
    public void cadastrarExposicao(Exposicao exposicao) throws ExposicaoJaCadastradaException {
        String sql = "INSERT INTO exposicao (nome) VALUES (?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, exposicao.getNome());
            stmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) {
                throw new ExposicaoJaCadastradaException("Já existe uma exposição com esse nome");
            }
            throw new RuntimeException("Erro ao cadastrar exposição: ", e);
        }
    }

    @Override
    public Exposicao buscarExposicao(String nome) {
        String sql = "SELECT id, nome FROM exposicao WHERE nome = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int idExposicao = rs.getInt("id");
                Exposicao exposicao = new Exposicao(rs.getString("nome"));

                carregarObrasDaExposicao(exposicao, idExposicao);
                return exposicao;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar exposição: ", e);
        }
        return null;
    }

    private void carregarObrasDaExposicao(Exposicao exposicao, int idExposicao) throws SQLException {
        String sql = """
            SELECT o.*
            FROM obra o
            JOIN exposicao_obra eo ON o.id = eo.obra_id
            WHERE eo.exposicao_id = ?
        """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idExposicao);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Obra obra = criarObra(rs);
                exposicao.adicionarObra(obra);
            }
        }
    }

    @Override
    public Vector<Exposicao> listarExposicoes() {
        Vector<Exposicao> exposicoes = new Vector<>();
        String sql = "SELECT id, nome FROM exposicao";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                Exposicao exp = new Exposicao(rs.getString("nome"));
                carregarObrasDaExposicao(exp, id);
                exposicoes.add(exp);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar exposições: ", e);
        }
        return exposicoes;
    }

    @Override
    public void adicionarObraNaExposicao(String nomeExposicao, Obra obra) throws ObraNaoEncontradaException {
        Integer idExposicao = buscarIdExposicao(nomeExposicao);
        Integer idObra = buscarIdObra(obra.getTitulo());

        if (idExposicao == null || idObra == null) {
            throw new ObraNaoEncontradaException("A obra não foi encontrada");
        }

        String sql = "INSERT INTO exposicao_obra (exposicao_id, obra_id) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idExposicao);
            stmt.setInt(2, idObra);
            stmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) {
                throw new ObraJaVinculadaAExposicaoException("A obra já está vinculada a esta exposição");
            }
            throw new RuntimeException("Erro ao vincular obra a exposição", e);
        }
    }

    @Override
    public void removerObraDaExposicao(String nomeExposicao, String tituloObra) throws ObraNaoEncontradaException {
        Integer idExposicao = buscarIdExposicao(nomeExposicao);
        Integer idObra = buscarIdObra(tituloObra);

        if (idExposicao == null || idObra == null) {
            throw new ObraNaoEncontradaException("A obra não foi encontrada");
        }

        String sql = "DELETE FROM exposicao_obra WHERE exposicao_id = ? AND obra_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idExposicao);
            stmt.setInt(2, idObra);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover obra da exposição: ", e);
        }
    }

    private Integer buscarIdExposicao(String nome) {
        String sql = "SELECT id FROM exposicao WHERE nome = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nome);
            ResultSet rs = stmt.executeQuery();

            return rs.next() ? rs.getInt("id") : null;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar exposição: ", e);
        }
    }

    private Integer buscarIdObra(String titulo) {
        String sql = "SELECT id FROM obra WHERE titulo = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, titulo);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getInt("id") : null;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar obra: ", e);
        }
    }

}
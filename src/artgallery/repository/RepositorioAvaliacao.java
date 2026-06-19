package artgallery.repository;

import artgallery.exception.NotaInvalidaException;
import artgallery.model.Avaliacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RepositorioAvaliacao {

    private final Connection connection;

    public RepositorioAvaliacao(Connection connection) {
        this.connection = connection;
    }

    public void cadastrar(int obraId, Avaliacao avaliacao) {
        String sql = """
            INSERT INTO avaliacao (obra_id, usuario, nota, comentario)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, obraId);
            ps.setString(2, avaliacao.getUsuario());
            ps.setInt(3, avaliacao.getNota());
            ps.setString(4, avaliacao.getComentario());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar avaliação", e);
        }
    }

    public List<Avaliacao> buscarPorObra(int obraId) {
        List<Avaliacao> avaliacoes = new ArrayList<>();

        String sql = """
            SELECT usuario, nota, comentario
            FROM avaliacao
            WHERE obra_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, obraId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                avaliacoes.add(new Avaliacao(
                        rs.getString("usuario"),
                        rs.getInt("nota"),
                        rs.getString("comentario")
                ));
            }
        } catch (SQLException | NotaInvalidaException e) {
            throw new RuntimeException("Erro ao buscar avaliações", e);
        }

        return avaliacoes;
    }

    public void removerPorObra(int obraId) {
        String sql = "DELETE FROM avaliacao WHERE obra_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, obraId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover avaliações da obra", e);
        }
    }

}

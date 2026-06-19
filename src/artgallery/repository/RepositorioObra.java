package artgallery.repository;

import artgallery.exception.ObraJaCadastradaException;
import artgallery.exception.ObraNaoEncontradaException;
import artgallery.model.*;

import java.sql.*;
import java.util.Vector;

public class RepositorioObra implements IRepositorioObra {

    private final Connection connection;

    public RepositorioObra(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void cadastrar(Obra obra) throws ObraJaCadastradaException {
        if (existeObra(obra.getTitulo(), obra.getAutor())) {
            throw new ObraJaCadastradaException("Já existe uma obra com esse título e autor.");
        }

        String sql = """
            INSERT INTO obra
            (titulo, autor, ativa, tipo_obra,
             resolucao, software_utilizado,
             numero_poligonos, engine,
             algoritmo, seed)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            preencherInsert(ps, obra);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar obra", e);
        }
    }

    @Override
    public Obra buscar(String titulo) {
        String sql = "SELECT id FROM obra WHERE titulo = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return null;
            }

            int id = rs.getInt("id");
            return buscarPorId(id);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar obra por título", e);
        }
    }

    @Override
    public void atualizar(Obra obra) throws ObraNaoEncontradaException {
        Integer obraId = buscarIdObra(obra.getTitulo());

        if (obraId == null) {
            throw new ObraNaoEncontradaException("Obra não encontrada para atualização.");
        }

        String sql = """
            UPDATE obra SET
                autor = ?,
                ativa = ?,
                resolucao = ?,
                software_utilizado = ?,
                numero_poligonos = ?,
                engine = ?,
                algoritmo = ?,
                seed = ?
            WHERE id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            preencherUpdate(ps, obra);
            ps.setInt(9, obraId);

            ps.executeUpdate();

            RepositorioAvaliacao repoAvaliacao = new RepositorioAvaliacao(connection);

            repoAvaliacao.removerPorObra(obraId);

            for (Avaliacao av : obra.getAvaliacoes()) {
                repoAvaliacao.cadastrar(obraId, av);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar obra", e);
        }
    }

    private Integer buscarIdObra(String titulo) {
        String sql = "SELECT id FROM obra WHERE titulo = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar id da obra", e);
        }
    }

    public Obra buscarPorId(int id) {
        String sql = "SELECT * FROM obra WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                return null;
            }

            Obra obra = criarObra(rs);
            int obraId = rs.getInt("id");

            RepositorioAvaliacao repoAvaliacao = new RepositorioAvaliacao(connection);

            for (Avaliacao av : repoAvaliacao.buscarPorObra(obraId)) {
                obra.adicionarAvaliacao(av);
            }

            return obra;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar obra por id", e);
        }
    }

    @Override
    public void remover(String titulo) throws ObraNaoEncontradaException {
        String sql = "UPDATE obra SET ativa = false WHERE titulo = ? AND ativa = true";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, titulo);
            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new ObraNaoEncontradaException("Obra não encontrada ou já inativa.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover obra", e);
        }
    }

    @Override
    public Vector<Obra> listar() {
        Vector<Obra> obras = new Vector<>();
        String sql = "SELECT * FROM obra";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            RepositorioAvaliacao repoAvaliacao = new RepositorioAvaliacao(connection);

            while (rs.next()) {
                Obra obra = criarObra(rs);
                int obraId = rs.getInt("id");

                for (Avaliacao av : repoAvaliacao.buscarPorObra(obraId)) {
                    obra.adicionarAvaliacao(av);
                }

                obras.add(obra);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar obras", e);
        }

        return obras;
    }

    private boolean existeObra(String titulo, String autor) {
        String sql = "SELECT 1 FROM obra WHERE titulo = ? AND autor = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, autor);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência da obra", e);
        }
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

    private void preencherInsert(PreparedStatement ps, Obra obra) throws SQLException {
        ps.setString(1, obra.getTitulo());
        ps.setString(2, obra.getAutor());
        ps.setBoolean(3, obra.isAtiva());

        if (obra instanceof PinturaDigital pd) {
            ps.setString(4, "PINTURA");
            ps.setString(5, pd.getResolucao());
            ps.setString(6, pd.getSoftwareUtilizado());
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BIGINT);

        } else if (obra instanceof Modelagem3D m3d) {
            ps.setString(4, "3D");
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.VARCHAR);
            ps.setInt(7, m3d.getNumeroPoligonos());
            ps.setString(8, m3d.getEngine());
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.BIGINT);

        } else if (obra instanceof ArteGenerativa ag) {
            ps.setString(4, "GENERATIVA");
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(9, ag.getAlgoritmo());
            ps.setLong(10, ag.getSeed());

        } else {
            throw new IllegalArgumentException("Tipo de obra inválido.");
        }
    }

    private void preencherUpdate(PreparedStatement ps, Obra obra) throws SQLException {
        ps.setString(1, obra.getAutor());
        ps.setBoolean(2, obra.isAtiva());

        ps.setNull(3, Types.VARCHAR); // resolucao
        ps.setNull(4, Types.VARCHAR); // software
        ps.setNull(5, Types.INTEGER); // poligonos
        ps.setNull(6, Types.VARCHAR); // engine
        ps.setNull(7, Types.VARCHAR); // algoritmo
        ps.setNull(8, Types.BIGINT);  // seed

        if (obra instanceof PinturaDigital pd) {
            ps.setString(3, pd.getResolucao());
            ps.setString(4, pd.getSoftwareUtilizado());

        } else if (obra instanceof Modelagem3D m3d) {
            ps.setInt(5, m3d.getNumeroPoligonos());
            ps.setString(6, m3d.getEngine());

        } else if (obra instanceof ArteGenerativa ag) {
            ps.setString(7, ag.getAlgoritmo());
            ps.setLong(8, ag.getSeed());
        }
    }

}

package br.edu.ifsc.fln.model.dao;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.domain.ECategoria;
import br.edu.ifsc.fln.model.domain.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServicoDAO {

    private Connection connection;

    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public void inserir(Servico servico) throws DAOException {
        String sql = "INSERT INTO servico(descricao, valor, categoria) VALUES(?,?,?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            // Caso "TODAS": insere uma linha para cada categoria com valores distintos
            if (servico.getCategoria() == ECategoria.TODAS) {
                // PEQUENO
                stmt.setString(1, servico.getDescricao());
                stmt.setDouble(2, servico.getValorPequeno());
                stmt.setString(3, ECategoria.PEQUENO.name());
                stmt.execute();

                // MEDIO
                stmt.setString(1, servico.getDescricao());
                stmt.setDouble(2, servico.getValorMedio());
                stmt.setString(3, ECategoria.MEDIO.name());
                stmt.execute();

                // GRANDE
                stmt.setString(1, servico.getDescricao());
                stmt.setDouble(2, servico.getValorGrande());
                stmt.setString(3, ECategoria.GRANDE.name());
                stmt.execute();

                // MOTO
                stmt.setString(1, servico.getDescricao());
                stmt.setDouble(2, servico.getValorMoto());
                stmt.setString(3, ECategoria.MOTO.name());
                stmt.execute();

                // PADRAO
                stmt.setString(1, servico.getDescricao());
                stmt.setDouble(2, servico.getValorPadrao());
                stmt.setString(3, ECategoria.PADRAO.name());
                stmt.execute();
            } else {
                // Categoria única: insere apenas uma linha com o valor correto
                stmt.setString(1, servico.getDescricao());

                switch (servico.getCategoria()) {
                    case PEQUENO -> stmt.setDouble(2, servico.getValorPequeno());
                    case MEDIO -> stmt.setDouble(2, servico.getValorMedio());
                    case GRANDE -> stmt.setDouble(2, servico.getValorGrande());
                    case MOTO -> stmt.setDouble(2, servico.getValorMoto());
                    case PADRAO -> stmt.setDouble(2, servico.getValorPadrao());
                }

                stmt.setString(3, servico.getCategoria().name());
                stmt.execute();
            }
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(ServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível salvar o registro no banco de dados!", ex);
            //return false;
        }
    }

    public void alterar(Servico servico) throws DAOException {
        String sql = "UPDATE servico SET descricao=?, categoria=?, valor=? WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, servico.getDescricao());
            if (servico.getCategoria() != null) {
                stmt.setString(2, servico.getCategoria().name());
                stmt.setDouble(3, servico.getValor());
                stmt.setInt(4, servico.getId());
                stmt.executeUpdate();
            }
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(ServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível atualizar o registro no banco de dados.", ex);
            //return false;
        }
    }

    public void remover(Servico servico) throws DAOException {
        String sql = "DELETE FROM servico WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, servico.getId());
            stmt.executeUpdate();
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(ServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível excluir  o registro do banco de dados.", ex);
            //return false;
        }
    }

    public List<Servico> listar() throws DAOException {
        String sql = "SELECT * FROM servico";
        List<Servico> retorno = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                Servico servico = new Servico();
                servico.setId(resultado.getInt("id"));
                servico.setDescricao(resultado.getString("descricao"));
                servico.setCategoria(ECategoria.valueOf(resultado.getString("categoria")));
                servico.setPontos(resultado.getInt("pontos"));
                servico.setValor(resultado.getDouble("valor"));

                double valor = resultado.getDouble("valor");
                ECategoria categoria = servico.getCategoria();
                switch (categoria) {
                    case PEQUENO -> servico.setValorPequeno(valor);
                    case MEDIO -> servico.setValorMedio(valor);
                    case GRANDE -> servico.setValorGrande(valor);
                    case MOTO -> servico.setValorMoto(valor);
                    case PADRAO -> servico.setValorPadrao(valor);
                }
                retorno.add(servico);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;
    }

    public Servico buscar(Servico servico) throws DAOException {
        String sql = "SELECT * FROM servico WHERE id=?";
        Servico retorno = null;
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, servico.getId());
            ResultSet resultado = stmt.executeQuery();
            if (resultado.next()) {
                retorno = new Servico();
                retorno.setId(resultado.getInt("id"));
                retorno.setDescricao(resultado.getString("descricao"));
                retorno.setCategoria(ECategoria.valueOf(resultado.getString("categoria")));
                retorno.setPontos(resultado.getInt("pontos"));
                retorno.setValor(resultado.getDouble("valor"));

                double valor = resultado.getDouble("valor");
                ECategoria categoria = retorno.getCategoria();
                switch (categoria) {
                    case PEQUENO -> retorno.setValorPequeno(valor);
                    case MEDIO -> retorno.setValorMedio(valor);
                    case GRANDE -> retorno.setValorGrande(valor);
                    case MOTO -> retorno.setValorMoto(valor);
                    case PADRAO -> retorno.setValorPadrao(valor);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;
    }

    public List<Servico> listarPorCategoria(ECategoria categoria) throws DAOException {
        List<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM servico WHERE categoria = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categoria.toString()); // ou categoria.name()
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Servico servico = new Servico();
                    servico.setId(rs.getInt("id"));
                    servico.setDescricao(rs.getString("descricao"));
                    servico.setValor(rs.getDouble("valor"));
                    servico.setCategoria(ECategoria.valueOf(rs.getString("categoria")));
                    lista.add(servico);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar serviços por categoria", e);
        }

        return lista;
    }
}

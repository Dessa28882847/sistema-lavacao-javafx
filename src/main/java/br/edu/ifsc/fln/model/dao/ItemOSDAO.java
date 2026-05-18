package br.edu.ifsc.fln.model.dao;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.domain.*;
import br.edu.ifsc.fln.model.domain.ItemOS;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ItemOSDAO {

    private Connection connection;
    
    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public void inserir(ItemOS itemOS) throws DAOException {
        String sql = "INSERT INTO item_os (valor_servico, observacoes, id_servico, numero_ordem_servico) VALUES(?,?,?,?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDouble(1, itemOS.getValorServico());
            stmt.setString(2, itemOS.getObservacoes());
            stmt.setInt(3, itemOS.getServico().getId());
            stmt.setLong(4, itemOS.getOrdemServico().getNumero());
            stmt.execute();
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(ItemOSDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível salvar o registro no banco de dados!", ex);
            //return false;
        }
    }

    public boolean alterar(ItemOS itemOS) {
        return true;
    }

    public void remover(ItemOS itemOS) throws DAOException {
        String sql = "DELETE FROM item_os WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, itemOS.getId());
            stmt.execute();
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(ItemOSDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível excluir  o registro do banco de dados.", ex);
            //return false;
        }
    }

    public List<ItemOS> listar() throws DAOException {
        String sql = "SELECT * FROM item_os";
        List<ItemOS> retorno = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                ItemOS itemOS = new ItemOS();
                Servico servico = new Servico();
                OrdemServico ordemServico = new OrdemServico();

                itemOS.setId(resultado.getInt("id"));
                itemOS.setValorServico(resultado.getDouble("valor_servico"));
                itemOS.setObservacoes(resultado.getString("observacoes"));

                servico.setId(resultado.getInt("id_servico"));
                ordemServico.setNumero(resultado.getInt("numero_ordem_servico"));

                ServicoDAO servicoDAO = new ServicoDAO();
                servicoDAO.setConnection(connection);
                servico = servicoDAO.buscar(servico);

                itemOS.setServico(servico);
                itemOS.setOrdemServico(ordemServico);
                retorno.add(itemOS);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ItemOSDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;
    }

    public List<ItemOS> listarPorOrdem(OrdemServico ordemServico) throws DAOException {
        String sql = "SELECT * FROM item_os WHERE numero_ordem_servico=?";
        List<ItemOS> retorno = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setLong(1, ordemServico.getNumero());
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                ItemOS itemOS = new ItemOS();
                Servico servico = new Servico();
                OrdemServico os = new OrdemServico();
                itemOS.setId(resultado.getInt("id"));
                itemOS.setValorServico(resultado.getDouble("valor_servico"));
                itemOS.setObservacoes(resultado.getString("observacoes"));

                servico.setId(resultado.getInt("id_servico"));
                os.setNumero(resultado.getInt("numero_ordem_servico"));

                ServicoDAO servicoDAO = new ServicoDAO();
                servicoDAO.setConnection(connection);
                servico = servicoDAO.buscar(servico);

                itemOS.setServico(servico);
                itemOS.setOrdemServico(os);

                retorno.add(itemOS);
            }
        } catch (SQLException ex) {
            Logger.getLogger(ItemOSDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;
    }

    public ItemOS buscar(int id) throws DAOException {
        String sql = "SELECT * FROM item_os WHERE id=?";
        ItemOS retorno = new ItemOS();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet resultado = stmt.executeQuery();
            if (resultado.next()) {
                retorno.setId(resultado.getInt("id"));
                retorno.setValorServico(resultado.getDouble("valor_servico"));
                retorno.setObservacoes(resultado.getString("observacoes"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(ItemOSDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;        
    }
}

package br.edu.ifsc.fln.model.dao;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.domain.*;

import java.sql.*;
import java.sql.Date;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrdemServicoDAO {

    private Connection connection;
    
    public Connection getConnection() {
        return connection;
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }

    public void inserir(OrdemServico ordemServico) throws DAOException {
        String sql = "INSERT INTO ordem_servico(numero, total, agenda, desconto, status, id_veiculo) VALUES(?,?,?,?,?,?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            connection.setAutoCommit(false);

            stmt.setLong(1, ordemServico.getNumero());
            stmt.setDouble(2, ordemServico.getTotal());
            stmt.setDate(3, Date.valueOf(ordemServico.getAgenda()));
            stmt.setDouble(4, ordemServico.getDesconto());
            if  (ordemServico.getStatus() != null) {
                stmt.setString(5, ordemServico.getStatus().name());
            } else {
                stmt.setString(5, EStatus.ABERTA.name());
            }
            stmt.setInt(6, ordemServico.getVeiculo().getId());
            stmt.execute();

            ItemOSDAO itemOSDAO = new ItemOSDAO();
            itemOSDAO.setConnection(connection);

            for (ItemOS itemOS : ordemServico.getItensOS()) {
                Servico servico = itemOS.getServico();
                itemOS.setOrdemServico(this.buscarUltimaOrdemServico());
                itemOSDAO.inserir(itemOS);
            }
            connection.commit();
            connection.setAutoCommit(true);
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível salvar o registro no banco de dados!", ex);
            //return false;
        }
    }

    public void alterar(OrdemServico ordemServico) throws DAOException {
        String sql = "UPDATE ordem_servico SET numero=?, total=?, agenda=?, desconto=?, status=?, id_veiculo=? WHERE numero=?";
        try {
            connection.setAutoCommit(false);
            ItemOSDAO itemOSDAO = new ItemOSDAO();
            itemOSDAO.setConnection(connection);
            ServicoDAO servicoDAO = new ServicoDAO();
            servicoDAO.setConnection(connection);

            OrdemServico ordemServicoAnterior = buscar(ordemServico.getNumero());
            List<ItemOS> itensOS = itemOSDAO.listarPorOrdem(ordemServicoAnterior);

            for (ItemOS ios : itensOS) {
                itemOSDAO.remover(ios);
            }

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setLong(1, ordemServico.getNumero());
            stmt.setDouble(2, ordemServico.getTotal());
            stmt.setDate(3, Date.valueOf(ordemServico.getAgenda()));
            stmt.setDouble(4, ordemServico.getDesconto());
            if  (ordemServico.getStatus() != null) {
                stmt.setString(5, ordemServico.getStatus().name());
            } else {
                stmt.setString(5, EStatus.ABERTA.name());
            }
            stmt.setInt(6,ordemServico.getVeiculo().getId());
            stmt.setLong(7, ordemServico.getNumero());
            stmt.execute();

            for (ItemOS ios : ordemServico.getItensOS()) {
                itemOSDAO.inserir(ios);
            }
            connection.commit();
            connection.setAutoCommit(true);
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível atualizar o registro no banco de dados.", ex);
            //return false;
        }
    }

    public void remover(OrdemServico ordemServico) throws DAOException {
        String sql = "DELETE FROM ordem_servico WHERE numero=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setLong(1, ordemServico.getNumero());
            stmt.execute();
            //return true;
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível excluir  o registro do banco de dados.", ex);
            //return false;
        }
    }

    public List<OrdemServico> listar() throws DAOException {
        String sql = "SELECT * FROM ordem_servico";
        List<OrdemServico> retorno = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                OrdemServico ordemServico = new OrdemServico();
                Veiculo veiculo = new Veiculo();
                List<ItemOS> itensOS = new ArrayList<>();

                ordemServico.setNumero(resultado.getInt("numero"));
                ordemServico.setAgenda(resultado.getDate("agenda").toLocalDate());
                ordemServico.setDesconto(resultado.getDouble("desconto"));
                ordemServico.setStatus(EStatus.valueOf(resultado.getString("status")));
                veiculo.setId(resultado.getInt("id_veiculo"));

                VeiculoDAO veiculoDAO = new VeiculoDAO();
                veiculoDAO.setConnection(connection);
                veiculo = veiculoDAO.buscar(veiculo);

                ItemOSDAO itemOSDAO = new ItemOSDAO();
                itemOSDAO.setConnection(connection);
                itensOS = itemOSDAO.listarPorOrdem(ordemServico);

                ordemServico.setVeiculo(veiculo);
                ordemServico.setItensOS(itensOS);
                retorno.add(ordemServico);
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;
    }
    
    public OrdemServico buscar(Integer numero) throws DAOException {
        String sql = "SELECT * FROM ordem_servico WHERE numero=?";
        OrdemServico retorno = new OrdemServico();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, numero);
            ResultSet resultado = stmt.executeQuery();
            if (resultado.next()) {
                Veiculo veiculo = new Veiculo();
                retorno.setNumero(resultado.getInt("numero"));
                retorno.setAgenda(resultado.getDate("agenda").toLocalDate());
                retorno.setDesconto(resultado.getDouble("desconto"));
                retorno.setStatus(Enum.valueOf(EStatus.class, resultado.getString("status")));
                veiculo.setId(resultado.getInt("id_veiculo"));

                VeiculoDAO veiculoDAO = new VeiculoDAO();
                veiculoDAO.setConnection(connection);
                retorno.setVeiculo(veiculoDAO.buscar(veiculo));

                ItemOSDAO itemOSDAO = new ItemOSDAO();
                itemOSDAO.setConnection(connection);
                retorno.setItensOS(itemOSDAO.listarPorOrdem(retorno));

                retorno.calcularServico();
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível realizar a pesquisa no banco de dados", ex);
        }
        return retorno;        
    }

    public OrdemServico buscarUltimaOrdemServico() throws DAOException {
        String sql = "SELECT max(numero) as max FROM ordem_servico";

        OrdemServico retorno = new OrdemServico();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();

            if (resultado.next()) {
                retorno.setNumero(resultado.getInt("max"));
                return retorno;
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return retorno;
    }

    public Map<Integer, List<int[]>> listarQuantidadeServicosPorMes() throws DAOException {
        String sql = "SELECT " +
                "    EXTRACT(YEAR FROM os.agenda) AS ano, " +
                "    EXTRACT(MONTH FROM os.agenda) AS mes, " +
                "    COUNT(ios.id) AS total_servicos " +
                "FROM " +
                "    ordem_servico os " +
                "INNER JOIN " +
                "    item_os ios ON os.numero = ios.numero_ordem_servico " +
                "GROUP BY " +
                "    ano, mes " +
                "ORDER BY " +
                "    ano, mes";

        Map<Integer, List<int[]>> retorno = new HashMap();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                int ano = resultado.getInt("ano");
                int mes = resultado.getInt("mes");
                int total = resultado.getInt("total_servicos");

                int[] dadosMes = new int[]{mes, total};

                // adiciona ou cria a lista
                retorno.computeIfAbsent(ano, k -> new ArrayList<>()).add(dadosMes);
            }
            return retorno;
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return retorno;
    }

    public List<ServicoPorMesRelatorio> listarRelatorioServicosPorMes() throws DAOException {
        String sql = "SELECT " +
                "    EXTRACT(YEAR FROM os.agenda) AS ano, " +
                "    EXTRACT(MONTH FROM os.agenda) AS mes, " +
                "    COUNT(ios.id) AS total_servicos " +
                "FROM " +
                "    ordem_servico os " +
                "INNER JOIN " +
                "    item_os ios ON os.numero = ios.numero_ordem_servico " +
                "GROUP BY " +
                "    ano, mes " +
                "ORDER BY " +
                "    ano, mes";

        List<ServicoPorMesRelatorio> relatorio = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet resultado = stmt.executeQuery();
            while (resultado.next()) {
                int ano = resultado.getInt("ano");
                int mesNumerico = resultado.getInt("mes");
                int totalServicos = resultado.getInt("total_servicos");

                // Converte o número do mês para o nome (em português)
                String nomeMes = Month.of(mesNumerico).getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));

                relatorio.add(new ServicoPorMesRelatorio(nomeMes, ano, totalServicos));
            }
        } catch (SQLException ex) {
            Logger.getLogger(OrdemServicoDAO.class.getName()).log(Level.SEVERE, null, ex);
            throw new DAOException("Não foi possível listar a quantidade de serviços por mês para o relatório.", ex);
        }
        return relatorio;
    }
}

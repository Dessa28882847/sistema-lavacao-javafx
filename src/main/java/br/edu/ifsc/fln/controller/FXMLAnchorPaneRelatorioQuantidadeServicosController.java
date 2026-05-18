/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.dao.OrdemServicoDAO;
import br.edu.ifsc.fln.model.database.Database;
import br.edu.ifsc.fln.model.database.DatabaseFactory;
import br.edu.ifsc.fln.model.domain.ServicoPorMesRelatorio;
import br.edu.ifsc.fln.utils.AlertDialog;
import java.net.URL;
import java.sql.Connection;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
//import net.sf.jasperreports.engine.JRException;
//import net.sf.jasperreports.engine.JasperFillManager;
//import net.sf.jasperreports.engine.JasperPrint;
//import net.sf.jasperreports.engine.JasperReport;
//import net.sf.jasperreports.engine.util.JRLoader;
//import net.sf.jasperreports.view.JasperViewer;

public class FXMLAnchorPaneRelatorioQuantidadeServicosController implements Initializable {

    @FXML
    private TableView<ServicoPorMesRelatorio> tableView;
    @FXML
    private TableColumn<ServicoPorMesRelatorio, Integer> tableColumnServicoAno;
    @FXML
    private TableColumn<ServicoPorMesRelatorio, String> tableColumnServicoMes;
    @FXML
    private TableColumn<ServicoPorMesRelatorio, Integer> tableColumnServicoQuantidade;
    @FXML
    private Button buttonImprimir;

    private List<ServicoPorMesRelatorio> listaServicosPorMes;
    private ObservableList<ServicoPorMesRelatorio> observableListServicosPorMes;

    private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();
    private final Database database = DatabaseFactory.getDatabase("mysql"); // Ajuste o tipo de banco
    private final Connection connection = database.conectar();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        ordemServicoDAO.setConnection(connection);
        carregarTableView();
    }

    private void carregarTableView() {
        try {
            listaServicosPorMes = ordemServicoDAO.listarRelatorioServicosPorMes();
        } catch (DAOException ex) {
            Logger.getLogger(FXMLAnchorPaneRelatorioQuantidadeServicosController.class.getName()).log(Level.SEVERE, null, ex);
            AlertDialog.exceptionMessage(ex);
            return;
        }

        tableColumnServicoAno.setCellValueFactory(new PropertyValueFactory<>("ano"));
        tableColumnServicoMes.setCellValueFactory(new PropertyValueFactory<>("mesNome"));
        tableColumnServicoQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidadeItensOS"));

        observableListServicosPorMes = FXCollections.observableArrayList(listaServicosPorMes);
        tableView.setItems(observableListServicosPorMes);
    }

    @FXML
    public void handleImprimir() throws JRException {
        URL url = getClass().getResource("/report/Flower_Landscape.jasper");
        JasperReport jasperReport = (JasperReport) JRLoader.loadObject(url);

        //null: caso não existam filtros
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, connection);

        //false: não deixa fechar a aplicação principal
        JasperViewer jasperViewer = new JasperViewer(jasperPrint, false);
        jasperViewer.setVisible(true);
    }
}

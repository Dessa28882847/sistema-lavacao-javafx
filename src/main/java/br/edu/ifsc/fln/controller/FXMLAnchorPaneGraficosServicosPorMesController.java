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
import br.edu.ifsc.fln.utils.AlertDialog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

import java.net.URL;
import java.sql.Connection;
import java.util.*;

public class FXMLAnchorPaneGraficosServicosPorMesController implements Initializable {

    @FXML
    private BarChart<String, Integer> barChart;
    @FXML
    private NumberAxis numberAxis;
    @FXML
    private CategoryAxis categoryAxis;

    private ObservableList<String> observableListMeses = FXCollections.observableArrayList();
    //atributos para manipulação do banco de dados
    private final Database database = DatabaseFactory.getDatabase("mysql");
    private final Connection connection = database.conectar();
    private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // nomes dos meses
        String[] meses = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};
        observableListMeses.addAll(Arrays.asList(meses));
        categoryAxis.setCategories(observableListMeses);

        ordemServicoDAO.setConnection(connection);

        try {
            Map<Integer, List<int[]>> dados = ordemServicoDAO.listarQuantidadeServicosPorMes();

            for (Map.Entry<Integer, List<int[]>> dadosItem : dados.entrySet()) {
                XYChart.Series<String, Integer> series = new XYChart.Series<>();
                series.setName(dadosItem.getKey().toString()); // ano

                for (int[] parMesQuantidade : dadosItem.getValue()) {
                    int mes = parMesQuantidade[0];         // 1 a 12
                    int quantidade = parMesQuantidade[1];  // número de serviços

                    String nomeMes = retornaNomeMes(mes);  // converte int em "Jan", "Fev" etc.
                    series.getData().add(new XYChart.Data<>(nomeMes, quantidade));
                }

                barChart.getData().add(series);
            }
        } catch (DAOException e) {
            AlertDialog.exceptionMessage(e);
        }
    }

    private String retornaNomeMes(int mes) {
        switch (mes) {
            case 1: return "Jan";
            case 2: return "Fev";
            case 3: return "Mar";
            case 4: return "Abr";
            case 5: return "Mai";
            case 6: return "Jun";
            case 7: return "Jul";
            case 8: return "Ago";
            case 9: return "Set";
            case 10: return "Out";
            case 11: return "Nov";
            case 12: return "Dez";
            default: return null;
        }
    }
}

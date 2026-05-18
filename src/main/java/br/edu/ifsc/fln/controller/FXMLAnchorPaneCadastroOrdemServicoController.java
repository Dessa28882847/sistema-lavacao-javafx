/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.dao.OrdemServicoDAO;
import br.edu.ifsc.fln.model.dao.OrdemServicoDAO;
import br.edu.ifsc.fln.model.database.Database;
import br.edu.ifsc.fln.model.database.DatabaseFactory;
import br.edu.ifsc.fln.model.domain.OrdemServico;
import br.edu.ifsc.fln.model.domain.OrdemServico;
import br.edu.ifsc.fln.utils.AlertDialog;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import javax.swing.*;
import java.awt.geom.Arc2D;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class FXMLAnchorPaneCadastroOrdemServicoController implements Initializable {

    
    @FXML
    private Button btnAlterar;

    @FXML
    private Button btExcluir;
    
    @FXML
    private Button btInserir;

    @FXML
    private Label lbOrdemServicoNumero;

    @FXML
    private Label lbOrdemServicoAgenda;

    @FXML
    private Label lbOrdemServicoTotal;

    @FXML
    private Label lbOrdemServicoDesconto;

    @FXML
    private RadioButton rbOrdemServicoPagoSim;

    @FXML
    private RadioButton rbOrdemServicoPagoNao;

    @FXML
    private Label lbOrdemServicoStatus;

    @FXML
    private Label lbOrdemServicoPlaca;

    @FXML
    private Label lbOrdemServicoClienteNome;

    @FXML
    private TableColumn<OrdemServico, String> tableColumnOrdemServicoNumero;

    @FXML
    private TableColumn<OrdemServico, String> tableColumnOrdemServicoAgenda;

    @FXML
    private TableColumn<OrdemServico, String> tableColumnOrdemServicoPlaca;

    @FXML
    private TableView<OrdemServico> tableViewOrdemServicos;
    
    private List<OrdemServico> listaOrdemServicos;
    private ObservableList<OrdemServico> observableListOrdemServicos;
    
    private final Database database = DatabaseFactory.getDatabase("mysql");
    private final Connection connection = database.conectar();
    private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();
    

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ordemServicoDAO.setConnection(connection);
        carregarTableViewOrdemServico();
        
        tableViewOrdemServicos.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> selecionarItemTableViewOrdemServicos(newValue));
    }     
    
    public void carregarTableViewOrdemServico() {
        tableColumnOrdemServicoNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        tableColumnOrdemServicoAgenda.setCellValueFactory(new PropertyValueFactory<>("agenda"));
        tableColumnOrdemServicoPlaca.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getVeiculo().getPlaca()));
        try {
            listaOrdemServicos = ordemServicoDAO.listar();
        } catch (DAOException ex) {
            AlertDialog.exceptionMessage(ex);
        }
        
        observableListOrdemServicos = FXCollections.observableArrayList(listaOrdemServicos);
        tableViewOrdemServicos.setItems(observableListOrdemServicos);
    }
    
    public void selecionarItemTableViewOrdemServicos(OrdemServico ordemServico) {
        if (ordemServico != null) {
            lbOrdemServicoNumero.setText(Long.toString(ordemServico.getNumero()));
            if (ordemServico.getAgenda() != null){
                lbOrdemServicoAgenda.setText(String.valueOf(ordemServico.getAgenda().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            }
            ordemServico.calcularServico();
            lbOrdemServicoTotal.setText(String.format("R$ %.2f", ordemServico.getTotal()));
            lbOrdemServicoDesconto.setText(String.format("R$ %.2f", ordemServico.getDesconto()));
            //Ver Radio Button
            lbOrdemServicoStatus.setText(ordemServico.getStatus().name());
            lbOrdemServicoPlaca.setText(ordemServico.getVeiculo().getPlaca());
            lbOrdemServicoClienteNome.setText(ordemServico.getVeiculo().getCliente().getNome());

        } else {
            lbOrdemServicoNumero.setText("");
            lbOrdemServicoAgenda.setText("");
            lbOrdemServicoTotal.setText("");
            lbOrdemServicoDesconto.setText("");
            lbOrdemServicoStatus.setText("");
            lbOrdemServicoPlaca.setText("");
            lbOrdemServicoClienteNome.setText("");
        }
    }
    
    @FXML
    public void handleBtInserir() throws IOException {
        OrdemServico ordemServico = new OrdemServico();
        boolean btConfirmarClicked = showFXMLAnchorPaneCadastroOrdemServicoDialog(ordemServico);
        if (btConfirmarClicked) {
            try {
                ordemServicoDAO.inserir(ordemServico);
                carregarTableViewOrdemServico();
            } catch (DAOException ex) {
                AlertDialog.exceptionMessage(ex);
            }
        } 
    }
    
    @FXML 
    public void handleBtAlterar() throws IOException {
        OrdemServico ordemServico = tableViewOrdemServicos.getSelectionModel().getSelectedItem();
        if (ordemServico != null) {
            boolean btConfirmarClicked = showFXMLAnchorPaneCadastroOrdemServicoDialog(ordemServico);
            if (btConfirmarClicked) {
                try {
                    ordemServicoDAO.alterar(ordemServico);
                    carregarTableViewOrdemServico();
                } catch (DAOException ex) {
                    AlertDialog.exceptionMessage(ex);
                }
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Esta operação requer a seleção \nde uma OrdemServico na tabela ao lado");
            alert.show();
        }
    }
    
    @FXML
    public void handleBtExcluir() throws IOException {
        OrdemServico ordemServico = tableViewOrdemServicos.getSelectionModel().getSelectedItem();
        if (ordemServico != null) {
            try {
                ordemServicoDAO.remover(ordemServico);
                carregarTableViewOrdemServico();
            } catch (DAOException ex) {
                AlertDialog.exceptionMessage(ex);
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Esta operação requer a seleção \nde uma OrdemServico na tabela ao lado");
            alert.show();
        }
    }

    private boolean showFXMLAnchorPaneCadastroOrdemServicoDialog(OrdemServico ordemServico) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(FXMLAnchorPaneCadastroOrdemServicoController.class.getResource("/view/FXMLAnchorPaneCadastroOrdemServicoDialog.fxml"));
        AnchorPane page = (AnchorPane) loader.load();
        
        //criação de um estágio de diálogo (StageDialog)
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Cadastro de OrdemServico");
        Scene scene = new Scene(page);
        dialogStage.setScene(scene);
        
        //enviando o obejto ordemServico para o controller
        FXMLAnchorPaneCadastroOrdemServicoDialogController controller = loader.getController();
        controller.setDialogStage(dialogStage);
        controller.setOrdemServico(ordemServico);
        
        //apresenta o diálogo e aguarda a confirmação do usuário
        dialogStage.showAndWait();
        
        return controller.isBtConfirmarClicked();
    }
}

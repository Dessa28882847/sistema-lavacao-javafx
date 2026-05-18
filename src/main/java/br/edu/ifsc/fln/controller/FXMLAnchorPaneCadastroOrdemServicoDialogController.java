/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package br.edu.ifsc.fln.controller;

import br.edu.ifsc.fln.exception.DAOException;
import br.edu.ifsc.fln.model.dao.*;
import br.edu.ifsc.fln.model.database.Database;
import br.edu.ifsc.fln.model.database.DatabaseFactory;
import br.edu.ifsc.fln.model.domain.*;
import br.edu.ifsc.fln.utils.AlertDialog;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.awt.geom.Arc2D;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FXMLAnchorPaneCadastroOrdemServicoDialogController implements Initializable {

    @FXML
    private Button btCancelar;

    @FXML
    private Button btConfirmar;

    @FXML
    private ComboBox<Veiculo> cbOrdemServicoPlaca;

    @FXML
    private TextField tfOrdemServicoClienteNome;

    @FXML
    private TextField tfOrdemServicoModeloDescricao;

    @FXML
    private TextField tfOrdemServicoMarcaNome;

    @FXML
    private TextField tfOrdemServicoCategoriaDescricao;

    @FXML
    private DatePicker dpOrdemServicoAgenda;

    @FXML
    private ComboBox<Servico> cbOrdemServicoDescricao;

    @FXML
    private TextField tfOrdemServicoValor;

    @FXML
    private TextField tfOrdemServicoObservacoes;

    @FXML
    private Button btAdicionar;

    @FXML
    private TextField tfOrdemServicoDesconto;

    @FXML
    private TextField tfOrdemServicoTotal;

    @FXML
    private ComboBox<EStatus> cbOrdemServicoStatus;

    @FXML
    private TableColumn<ItemOS, String> tableColumnServico;

    @FXML
    private TableColumn<ItemOS, Double> tableColumnValor;

    @FXML
    private TableColumn<ItemOS, String> tableColumnObservacoes;

    @FXML
    private TableView<ItemOS> tableViewItensOS;

    private List<Servico> listaServicos;
    private List<Veiculo> listaVeiculos;
    private ObservableList<Servico> observableListServicos;
    private ObservableList<Veiculo> observableListVeiculo;
    private ObservableList<ItemOS> observableListItensOS;
    private ObservableList<EStatus> observableListStatus;

    private final Database database = DatabaseFactory.getDatabase("mysql");
    private final Connection connection = database.conectar();
    private final VeiculoDAO veiculoDAO = new VeiculoDAO();
    private final ServicoDAO servicoDAO = new ServicoDAO();
    
    private Stage dialogStage;
    private boolean btConfirmarClicked = false;
    private OrdemServico ordemServico;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        veiculoDAO.setConnection(connection);
        servicoDAO.setConnection(connection);
        carregarComboBoxVeiculos();
        carregarComboBoxServicosTodos();
        cbOrdemServicoPlaca.setOnAction(event -> {
            Veiculo veiculoSelecionado = cbOrdemServicoPlaca.getSelectionModel().getSelectedItem();

            if (veiculoSelecionado != null && veiculoSelecionado.getModelo() != null) {
                ECategoria categoria = veiculoSelecionado.getModelo().getCategoria();

                if (categoria != null) {
                    carregarComboBoxServicos(categoria);
                } else {
                    cbOrdemServicoDescricao.getItems().clear(); // limpa se categoria nula
                }
            } else {
                cbOrdemServicoDescricao.getItems().clear(); // limpa se nenhum veículo selecionado
            }
        });
        carregarComboBoxStatus();

        tfOrdemServicoDesconto.setText("0,00");
        setFocusLostHandle();

        tableColumnServico.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getServico().getDescricao()));
        tableColumnValor.setCellValueFactory(new PropertyValueFactory<>("valorServico"));
        tableColumnObservacoes.setCellValueFactory(new PropertyValueFactory<>("observacoes"));

        cbOrdemServicoPlaca.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> preencherDadosVeiculo(newValue));
    }

    private void carregarComboBoxServicosTodos() {
        try {
            listaServicos = servicoDAO.listar();
            observableListServicos = FXCollections.observableArrayList(listaServicos);
            cbOrdemServicoDescricao.setItems(observableListServicos);
        } catch (DAOException ex) {
            AlertDialog.exceptionMessage(ex);
        }
    }

    private void carregarComboBoxServicos(ECategoria categoria) {
        try {
            List<Servico> listaFiltrada = servicoDAO.listarPorCategoria(categoria);
            ObservableList<Servico> observableFiltrada = FXCollections.observableArrayList(listaFiltrada);
            cbOrdemServicoDescricao.setItems(observableFiltrada);
        } catch (DAOException ex) {
            AlertDialog.exceptionMessage(ex);
        }
    }

    private void carregarComboBoxStatus() {
        observableListStatus = FXCollections.observableArrayList(EStatus.values());
        cbOrdemServicoStatus.setItems(observableListStatus);
    }

    private void carregarComboBoxVeiculos() {
        try {
            listaVeiculos = veiculoDAO.listar();
            observableListVeiculo = FXCollections.observableArrayList(listaVeiculos);
            cbOrdemServicoPlaca.setItems(observableListVeiculo);
        } catch (DAOException ex) {
            AlertDialog.exceptionMessage(ex);
        }
    }

    private void setFocusLostHandle() {
        tfOrdemServicoDesconto.focusedProperty().addListener((ov, oldV, newV) -> {
            if (!newV) { // focus lost
                if (tfOrdemServicoDesconto.getText() != null && !tfOrdemServicoDesconto.getText().isEmpty()) {
                    try {
                        String texto = tfOrdemServicoDesconto.getText().trim().replace(",", ".");
                        double desconto = Double.parseDouble(texto);
                        ordemServico.setDesconto(desconto);
                    } catch (NumberFormatException e) {
                        ordemServico.setDesconto(0.0); // ou mostrar alerta
                    }

                    // Atualiza o total com base nos itens + novo desconto
                    double total = ordemServico.calcularServico();
                    tfOrdemServicoTotal.setText(String.format("%.2f", total));
                }
            }
        });
    }

    private void preencherDadosVeiculo(Veiculo veiculo) {
        if (veiculo != null) {
            tfOrdemServicoClienteNome.setText(veiculo.getCliente().getNome());
            tfOrdemServicoModeloDescricao.setText(veiculo.getModelo().getDescricao());
            tfOrdemServicoMarcaNome.setText(veiculo.getModelo().getMarca().getNome());
            tfOrdemServicoCategoriaDescricao.setText(veiculo.getModelo().getCategoria().toString());

            tfOrdemServicoClienteNome.setDisable(true);
            tfOrdemServicoModeloDescricao.setDisable(true);
            tfOrdemServicoMarcaNome.setDisable(true);
            tfOrdemServicoCategoriaDescricao.setDisable(true);
        } else {
            tfOrdemServicoClienteNome.clear();
            tfOrdemServicoModeloDescricao.clear();
            tfOrdemServicoMarcaNome.clear();
            tfOrdemServicoCategoriaDescricao.clear();
        }
    }

    public boolean isBtConfirmarClicked() {
        return btConfirmarClicked;
    }

    public void setBtConfirmarClicked(boolean btConfirmarClicked) {
        this.btConfirmarClicked = btConfirmarClicked;
    }

    public Stage getDialogStage() {
        return dialogStage;
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public void setOrdemServico(OrdemServico ordemServico) {
        this.ordemServico = ordemServico;
        if(ordemServico.getNumero() != 0) {
            cbOrdemServicoPlaca.getSelectionModel().select(this.ordemServico.getVeiculo());
            dpOrdemServicoAgenda.setValue(this.ordemServico.getAgenda());
            observableListItensOS = FXCollections.observableArrayList(this.ordemServico.getItensOS());
            tableViewItensOS.setItems(observableListItensOS);
            tfOrdemServicoDesconto.setText(String.format("%.2f", this.ordemServico.getDesconto()));
            tfOrdemServicoTotal.setText(String.format("%.2f", this.ordemServico.getTotal()));
            cbOrdemServicoStatus.getSelectionModel().select(this.ordemServico.getStatus());

            // Seleciona o primeiro serviço da lista (caso exista)
            if (!ordemServico.getItensOS().isEmpty()) {
                ItemOS item = ordemServico.getItensOS().get(0);
                cbOrdemServicoDescricao.getSelectionModel().select(item.getServico());
                tfOrdemServicoObservacoes.setText(item.getObservacoes());

                // Atualiza valor com base na categoria do veículo
                if (ordemServico.getVeiculo() != null && item.getServico() != null) {
                    ECategoria categoria = ordemServico.getVeiculo().getModelo().getCategoria();
                    double valor = switch (categoria) {
                        case TODAS -> 0.0;
                        case PEQUENO -> item.getServico().getValorPequeno();
                        case MEDIO -> item.getServico().getValorMedio();
                        case GRANDE -> item.getServico().getValorGrande();
                        case MOTO -> item.getServico().getValorMoto();
                        case PADRAO -> item.getServico().getValorPadrao();
                    };
                    tfOrdemServicoValor.setText(String.format("%.2f", valor));
                }
            }
        }
    }

    @FXML
    public void handleBtAdicionar() throws DAOException {
        Servico servicoSelecionado = cbOrdemServicoDescricao.getSelectionModel().getSelectedItem();

        if (servicoSelecionado != null) {
            try {
                servicoSelecionado = servicoDAO.buscar(servicoSelecionado); // garantir que vem com os valores certos

                if (servicoSelecionado != null) {
                    ItemOS itemOS = new ItemOS();
                    itemOS.setServico(servicoSelecionado);
                    itemOS.setValorServico(servicoSelecionado.getValor());
                    itemOS.setObservacoes(tfOrdemServicoObservacoes.getText());

                    // Define o valor: usa o digitado ou busca pelo tipo do veículo
                    String valorTexto = tfOrdemServicoValor.getText().replace(",", ".");
                    if (valorTexto != null && !valorTexto.isEmpty()) {
                        try {
                            double valorDigitado = Double.parseDouble(valorTexto);
                            itemOS.setValorServico(valorDigitado);  // ✔ define o valor manualmente
                        } catch (NumberFormatException e) {
                            exibirAlertaErro("Valor inválido", "Informe um valor numérico válido.");
                            return;
                        }
                    } else {
                        // Valor automático com base na categoria do veículo
                        if (ordemServico.getVeiculo() != null) {
                            ECategoria categoria = ordemServico.getVeiculo().getModelo().getCategoria();
                            double valorPorCategoria = switch (categoria) {
                                case PEQUENO -> servicoSelecionado.getValorPequeno();
                                case MEDIO -> servicoSelecionado.getValorMedio();
                                case GRANDE -> servicoSelecionado.getValorGrande();
                                case MOTO -> servicoSelecionado.getValorMoto();
                                case PADRAO -> servicoSelecionado.getValorPadrao();
                                default -> 0.0;
                            };
                            itemOS.setValorServico(valorPorCategoria);
                        }
                    }

                    // Adiciona item à OS
                    if (ordemServico.getItensOS() == null) {
                        ordemServico.setItensOS(new ArrayList<>());
                    }

                    ordemServico.add(itemOS);

                    if (observableListItensOS == null) {
                        observableListItensOS = FXCollections.observableArrayList();
                        tableViewItensOS.setItems(observableListItensOS);
                    }

                    observableListItensOS.setAll(ordemServico.getItensOS());

                    // Aplica o desconto, se houver
                    try {
                        String textoDesconto = tfOrdemServicoDesconto.getText().replace(",", ".");
                        double desconto = Double.parseDouble(textoDesconto);
                        ordemServico.setDesconto(desconto);
                    } catch (NumberFormatException e) {
                        ordemServico.setDesconto(0.0);
                    }

                    // Atualiza o total
                    tfOrdemServicoTotal.setText(String.format("%.2f", ordemServico.calcularServico()));

                } else {
                    exibirAlertaErro("Serviço não encontrado", "O serviço selecionado não foi encontrado.");
                }

            } catch (DAOException ex) {
                throw new DAOException("Erro ao buscar serviço no banco de dados!", ex);
            }

        } else {
            exibirAlertaErro("Serviço não selecionado", "Por favor, selecione um serviço antes de adicionar.");
        }
        tfOrdemServicoObservacoes.clear();
        tfOrdemServicoValor.clear();
    }


    private void exibirAlertaErro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    @FXML
    public void handleBtConfirmar() {
        if (validarEntradaDeDados()) {
            ordemServico.setVeiculo(cbOrdemServicoPlaca.getSelectionModel().getSelectedItem());
            ordemServico.setAgenda(dpOrdemServicoAgenda.getValue());
            ordemServico.setStatus(cbOrdemServicoStatus.getSelectionModel().getSelectedItem());
            ordemServico.setDesconto(Double.parseDouble(tfOrdemServicoDesconto.getText()));
            btConfirmarClicked = true;
            dialogStage.close();
        }
    }
    
    @FXML
    public void handleBtCancelar() {
        dialogStage.close();
    }
    
    //método para validar a entrada de dados
    private boolean validarEntradaDeDados() {
        String errorMessage = "";
        if(cbOrdemServicoPlaca.getSelectionModel().getSelectedItem() == null){
            errorMessage += "Selecione uma placa.\n";
        }

        if (tableViewItensOS.getItems().isEmpty()) {
            errorMessage += "Nenhum serviço adicionado.\n";
        }
        
        if (errorMessage.length() == 0) {
            return true;
        } else {
            //exibindo uma mensagem de erro
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro no cadastro");
            alert.setHeaderText("Corrija os campos inválidos!");
            alert.setContentText(errorMessage);
            alert.show();
            return false;
        }
    }
}

package br.edu.ifsc.fln.model.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdemServico {

    private int numero;
    private double total;
    private LocalDate agenda;
    private double desconto;

    private EStatus status;
    private List<ItemOS> itensOS;
    private Veiculo veiculo;

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public double getTotal() {
        return total;
    }

    public LocalDate getAgenda() {
        return agenda;
    }

    public void setAgenda(LocalDate agenda) {
        this.agenda = agenda;
    }

    public double getDesconto() {
        return desconto;
    }

    public void setDesconto(double desconto) {
        this.desconto = desconto;
    }

    public EStatus getStatus() {
        return status;
    }

    public void setStatus(EStatus status) {
        this.status = status;
    }

    public List<ItemOS> getItensOS() {
        return itensOS;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public void setItensOS(List<ItemOS> itensOS) {
        this.itensOS = itensOS;
    }

    public OrdemServico() {
    }

    public OrdemServico(int numero, LocalDate agenda, double desconto, EStatus status, Veiculo veiculo) {
        this.numero = numero;
        this.agenda = agenda;
        this.desconto = desconto;
        this.status = status;
        this.veiculo = veiculo;
    }

    public void add(ItemOS itemOS) {
        if(itensOS == null) {
            itensOS = new ArrayList<>();
        }
        itensOS.add(itemOS);
        itemOS.setOrdemServico(this);
    }

    public void remove(ItemOS itemOS) {
        itensOS.remove(itemOS);
        itemOS.setOrdemServico(null);
    }

    public Double calcularServico() {
        this.total = 0;

        for(ItemOS itemOS : this.getItensOS()) {
            total = total + itemOS.getValorServico();
        }
        if(desconto > 0) {
            total = total - desconto;
        }
        return total;
    }
}

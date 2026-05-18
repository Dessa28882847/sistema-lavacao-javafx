package br.edu.ifsc.fln.model.domain;

public class ServicoPorMesRelatorio {
    private String mesNome; // Ex: "Julho"
    private int ano;       // Ex: 2024
    private int quantidadeItensOS;

    public ServicoPorMesRelatorio(String mesNome, int ano, int quantidadeItensOS) {
        this.mesNome = mesNome;
        this.ano = ano;
        this.quantidadeItensOS = quantidadeItensOS;
    }

    public String getMesNome() {
        return mesNome;
    }

    public void setMesNome(String mesNome) {
        this.mesNome = mesNome;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public int getQuantidadeItensOS() {
        return quantidadeItensOS;
    }

    public void setQuantidadeItensOS(int quantidadeItensOS) {
        this.quantidadeItensOS = quantidadeItensOS;
    }
}

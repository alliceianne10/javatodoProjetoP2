package br.upe.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Tarefa {

    private String descricao;
    private LocalDate dataCriacao;
    private LocalDate dataFinalizacao;
    private LocalDate dataVencimento;
    private boolean finalizada = false;
    //se colocar boolean com o b maiusculo, o Jackson pode simplesmente ignorar o status de concluído ao salvar no JSON ou criar a chave com outro nome.
    private int ordem;
    private String titulo;
    private List<String> tags = new ArrayList<>();

    public Tarefa() {

    }

    public Tarefa(String titulo, String descricao, int ordem) {
        this.dataCriacao = LocalDate.now();
        this.titulo = titulo;
        this.descricao = descricao;
        this.ordem = ordem;
    }

    public Tarefa(String titulo, String descricao, int ordem, LocalDate dataVencimento){
        this.dataCriacao = LocalDate.now();
        this.dataVencimento = dataVencimento;
        this.titulo = titulo;
        this.descricao = descricao;
        this.ordem = ordem;
    }

    public void adicionarTag(String tag){
        if (tag != null && !tag.isBlank() && !tags.contains(tag)){
            tags.add(tag);
        }
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDate getDataFinalizacao() {
        return dataFinalizacao;
    }

    public void setDataFinalizacao(LocalDate dataFinalizacao) {
        this.dataFinalizacao = dataFinalizacao;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    @JsonIgnore
    public String getDataVencimentoNome() {
        if (dataVencimento == null){
            return "";
        }
        return dataVencimento.toString().replaceFirst("T", " ");
    }

    public void setDataVencimento(LocalDate dataVencimento) {
        this.dataVencimento = dataVencimento;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public void setFinalizada(boolean finalizada) {
        this.finalizada = finalizada;
        this.setDataFinalizacao(LocalDate.now());
    }

    public int getOrdem() {
        return ordem;
    }

    public void setOrdem(int ordem) {
        this.ordem = ordem;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}

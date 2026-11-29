package br.upe.controller;

import br.upe.armazenar.GerenciadorTarefasJSON;
import br.upe.model.Tarefa;
import br.upe.model.TarefaTableModel;

import javax.swing.event.TableModelListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TarefaControlador {

    // Atributos
    private TarefaTableModel tarefaTableModel;
    // Armazenar dados
    private GerenciadorTarefasJSON gerenciadorTarefasJSON;

    //Construtor
    public TarefaControlador() {
        tarefaTableModel = new TarefaTableModel();
        gerenciadorTarefasJSON = new GerenciadorTarefasJSON();

        GerenciadorTarefasJSON.DadosTarefas dados = gerenciadorTarefasJSON.carregar();
        if (dados != null) {
            this.tarefaTableModel.setTarefasAtivas(dados.getAtivas());
            this.tarefaTableModel.setTarefasFinalizadas(dados.getFinalizadas());
        }
    }


    //Metodos de negocio
    public void adicionarTarefaAtiva(Tarefa tarefa) {
        this.tarefaTableModel.getTarefasAtivas().add(tarefa);
        this.tarefaTableModel.fireTableDataChanged();
        this.salvar();
    }

    public void exibirFinalizadas(boolean exibir) {
        tarefaTableModel.setExibirFinalizadas(exibir);
    }

    public int proximaOrdem(){
        int totalTarefas = tarefaTableModel.getTarefasAtivas().size();

        if (!tarefaTableModel.isExibirFinalizadas()){
            totalTarefas += getTarefaTableModel().getTarefasFinalizadas().size();
        }

        return totalTarefas;
    }

    public void salvar() {
        gerenciadorTarefasJSON.salvar(
                tarefaTableModel.getTarefasAtivas(),
                tarefaTableModel.getTarefasFinalizadas());
    }

    public void removerTarefa(int index) {
        Tarefa removida = this.tarefaTableModel.removerTarefa(index);
        if (removida != null) {
            this.salvar();
            //grava a exclusao no arquivo tarefas.json
        }
    }

    public void editarTarefa(int index, String titulo, String descricao, List<String> tags, LocalDate vencimento) {
        this.tarefaTableModel.editarTarefa(index, titulo, descricao, tags, vencimento);
        this.salvar();
    }

    public void filtrarPorTag(String tag){
        tarefaTableModel.setFiltroTags(tag);
    }


    //Getter e Setters

    public TarefaTableModel getTarefaTableModel() {
        return tarefaTableModel;
    }

    public void setTarefaTableModel(TarefaTableModel tarefaTableModel) {
        this.tarefaTableModel = tarefaTableModel;
    }

}

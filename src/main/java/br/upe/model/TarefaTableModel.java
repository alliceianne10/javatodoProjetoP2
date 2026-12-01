package br.upe.model;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TarefaTableModel extends AbstractTableModel {
    private List<Tarefa> tarefasFinalizadas;
    private List<Tarefa> tarefasAtivas;

    private String filtroTags;
    private List<Tarefa> tarefasVisiveis;

    private boolean exibirFinalizadas;
    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yy");

    public TarefaTableModel() {
        tarefasAtivas = new ArrayList<>();
        tarefasFinalizadas = new ArrayList<>();
        tarefasVisiveis = new ArrayList<>();
    }

    @Override
    public int getRowCount() {
        return tarefasVisiveis.size();
    }

    @Override
    public int getColumnCount() {
        return 2;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Tarefa tarefa = tarefasVisiveis.get(rowIndex);
        switch (columnIndex) {
            case 0 : return tarefa.isFinalizada();
            case 1 : return montarTexto(tarefa);
        }
        return null;
    }

    private String montarTexto(Tarefa tarefa){
        String texto = "<html>";
        boolean temLinha = false;

        if (tarefa.getTitulo() != null && !tarefa.getTitulo().isBlank()){
            texto += "<span style='font-size:14pt'><b>" + tarefa.getTitulo() + "</b></span>";
            temLinha = true;
        }

        if (tarefa.getDescricao() != null && !tarefa.getDescricao().isBlank()){
            if (temLinha){
                texto += "<br>";
            }

            texto += tarefa.getDescricao();
            temLinha = true;
        }

        if (!tarefa.getTags().isEmpty()){
            if (temLinha){
                texto += "<br>";
            }

            texto += "<font color = 'gray' size = '-1'>";
            for(String tag : tarefa.getTags()){
                texto += "#" + tag + " ";
            }

            texto += "</font>";
            temLinha = true;
        }

        if (tarefa.isFinalizada() && tarefa.getDataFinalizacao() != null) {
            if (temLinha){
                texto += "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;";
            }
            String dataFinalizaçaoFormatada = tarefa.getDataFinalizacao().format(formatador);
            texto += "<font color = 'blue' size = '3'> Tarefa completada em " + dataFinalizaçaoFormatada + "</font>";
        } else if (tarefa.getDataVencimento() != null){
            LocalDate dataVencimento = tarefa.getDataVencimento();
            if (temLinha){
                texto += "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;";
            }

            String dataVencimentoFormatada = dataVencimento.format(formatador);
            LocalDate dataAgora = LocalDate.now();

            if (dataAgora.isAfter(dataVencimento)){
                texto += "<font color = 'red' size = '3'> Tarefa atrasada: " + dataVencimentoFormatada + "</font>";
            }else if (dataAgora.isEqual(dataVencimento) ) {
                texto += "<font color = 'blue' size = '3'> Para Hoje: " + dataVencimentoFormatada + "</font>"; //ajeitar
            }else if (dataAgora.isEqual(dataVencimento.minusDays(1))){
                texto += "<font color = 'blue' size = '3'> Para Amanhã: " + dataVencimentoFormatada + "</font>";
            }
            else {
                texto += "<font color = 'blue' size = '3'> Data: " + dataVencimentoFormatada + "</font>";
            }
        }

        return texto + "</html>";
    }

    public Class getColumnClass(int c) {
        switch (c) {
            case 0 : return Boolean.class;
            case 1 : return String.class;
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 0;
        //única célula editável
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        Tarefa tarefa = tarefasVisiveis.get(rowIndex);
        tarefa.setFinalizada((Boolean) aValue);
        if (this.exibirFinalizadas) {
            if ((Boolean) aValue) {
                tarefasFinalizadas.add(tarefa);
            } else {
                tarefasFinalizadas.remove(tarefa);
            }
        } else {
            if ((Boolean) aValue) {
                tarefasAtivas.remove(tarefa);
                tarefasFinalizadas.add(tarefa);
            }
        }
        this.fireTableDataChanged();
    }


    public void setExibirFinalizadas(boolean selecionado) {
        this.exibirFinalizadas = selecionado;
        if (this.exibirFinalizadas) {
            this.tarefasAtivas.addAll(this.tarefasFinalizadas);
        } else {
            this.tarefasAtivas.removeAll(this.tarefasFinalizadas);
        }
        this.fireTableDataChanged();
    }

    public List<Tarefa> getTarefasFinalizadas() {
        return tarefasFinalizadas;
    }

    public void setTarefasFinalizadas(List<Tarefa> tarefasFinalizadas) {
        if (tarefasFinalizadas != null) {
            this.tarefasFinalizadas = tarefasFinalizadas;
            this.fireTableDataChanged();
        }
    }

    public List<Tarefa> getTarefasAtivas() {
        return tarefasAtivas;
    }

    public void setTarefasAtivas(List<Tarefa> tarefasAtivas) {
        if (tarefasAtivas != null) {
            this.tarefasAtivas = tarefasAtivas;
            this.fireTableDataChanged();
        }
    }

    public boolean isExibirFinalizadas() {
        return exibirFinalizadas;
    }

    public Tarefa removerTarefa(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < tarefasVisiveis.size()) {
            Tarefa removida = tarefasVisiveis.get(rowIndex);
            tarefasAtivas.remove(removida);
            tarefasFinalizadas.remove(removida);
            //remove as atividades finalizadas
            this.fireTableDataChanged();
            return removida;
        }
        return null;
    }

    public void editarTarefa(int index, String novoTitulo, String novaDescricao, List<String> novasTags, LocalDate novoVencimento) {
        if (index>= 0 && index < tarefasVisiveis.size()) {
            Tarefa tarefa = tarefasVisiveis.get(index);
            tarefa.setTitulo(novoTitulo);
            tarefa.setDescricao(novaDescricao);
            tarefa.setTags(novasTags);
            tarefa.setDataVencimento(novoVencimento);

            this.fireTableDataChanged();
        }
    }

    private void atualizarVisiveis(){
        tarefasVisiveis = new ArrayList<>();

        for (Tarefa tarefa : tarefasAtivas){
            if (filtroTags == null || tarefa.getTags().contains(filtroTags)){
                tarefasVisiveis.add(tarefa);
            }
        }
    }

    @Override
    public void fireTableDataChanged(){
        atualizarVisiveis();
        super.fireTableDataChanged();
    }

    public void setFiltroTags(String tag){
        this.filtroTags = tag;
        fireTableDataChanged();
    }

    public Set<String> getTagsExistentes(){
        Set<String> tags = new TreeSet<>();

        for (Tarefa tarefa : tarefasAtivas){
            tags.addAll(tarefa.getTags());
        }

        for (Tarefa tarefa : tarefasFinalizadas){
            tags.addAll(tarefa.getTags());
        }

        return tags;
    }

     public List<Tarefa> getTarefasVisiveis() {
        return tarefasVisiveis;
    }
}

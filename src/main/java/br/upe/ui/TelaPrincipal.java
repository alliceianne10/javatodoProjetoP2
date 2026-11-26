package br.upe.ui;

import br.upe.controller.TarefaControlador;
import br.upe.model.Tarefa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

public class TelaPrincipal {
    private JPanel pnlMain;
    private JTextField txtTituloTarefa;
    private JButton btnAdicionarTarefa;
    private JButton btnExcluirTarefa;
    private JPanel pnlAdicionar;
    private JTable tblTarefas;
    private JCheckBox chkExibirFinalizadas;
    private JFormattedTextField txtTempoTarefa;
    private JTextField txtDescricaoTarefa;
    private JTextField txtTags;
    private JLabel textoPrazo;
    private List<Tarefa> tarefas;
    private TarefaControlador controlador;

    public TelaPrincipal() {
        super();

        camposFantasmas();

        tarefas = new ArrayList<>();

        btnAdicionarTarefa.addActionListener(e -> {
            adicionarTarefaCampos();
            KeyboardFocusManager.getCurrentKeyboardFocusManager().clearFocusOwner();
        });

        // Os campos nesse loop reagirao ao enter e adicionarao a tarefa
        for (JTextField campo : List.of(txtDescricaoTarefa, txtTags, txtTempoTarefa, txtTituloTarefa)) {
            campo.addActionListener(e -> btnAdicionarTarefa.doClick());
        }

        chkExibirFinalizadas.addActionListener(e -> {
            boolean selecionado = ((JCheckBox) e.getSource()).isSelected();
            controlador.exibirFinalizadas(selecionado);
        });

        btnExcluirTarefa.addActionListener(e -> {
            int[] linhasSelecionada = tblTarefas.getSelectedRows();

            if (linhasSelecionada.length == 1) {
                int confirmacao = JOptionPane.showConfirmDialog(
                        pnlMain,
                        "Deseja realmente excluir a tarefa selecionada?",
                        "Confirmar exclusão",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmacao == JOptionPane.YES_OPTION) {
                    controlador.removerTarefa(linhasSelecionada[0]);

                    //Limpa a seleçao e força a tabela a se redesenhar na hora
                    tblTarefas.clearSelection();
                    tblTarefas.revalidate();
                    tblTarefas.repaint();
                }
            } else if (linhasSelecionada.length > 1) {
                int confirmacao = JOptionPane.showConfirmDialog(
                        pnlMain,
                        "Deseja realmente excluir as tarefas selecionada?",
                        "Confirmar exclusão",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmacao == JOptionPane.YES_OPTION) {
                    for(int i = linhasSelecionada.length - 1; i >= 0; i--) {
                        controlador.removerTarefa(linhasSelecionada[linhasSelecionada[i]]);
                    }

                    tblTarefas.clearSelection();
                    tblTarefas.revalidate();
                    tblTarefas.repaint();
                }
            } else {
                JOptionPane.showMessageDialog(
                        pnlMain,
                        "Selecione uma tarefa para excluir",
                        "Nenhuma tarefa selecionada",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });
    }

    private void camposFantasmas(){
        txtTituloTarefa.putClientProperty("JTextField.placeholderText", "Criar uma tarefa...");
        txtDescricaoTarefa.putClientProperty("JTextField.placeholderText", "Descrição");
        txtTags.putClientProperty("JTextField.placeholderText", "Tags");

        definirCamposVisiveis(false);

        txtTituloTarefa.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e){
                definirCamposVisiveis(true);
            }
        });

        FocusAdapter recolher = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e ){
                SwingUtilities.invokeLater(() -> recolherSeVazio());
            }
        };

        txtTituloTarefa.addFocusListener(recolher);
        txtDescricaoTarefa.addFocusListener(recolher);
        txtTags.addFocusListener(recolher);
    }

    private void definirCamposVisiveis(boolean visivel){
        txtDescricaoTarefa.setVisible(visivel);
        txtTags.setVisible(visivel);
        txtTempoTarefa.setVisible(visivel);
        textoPrazo.setVisible(visivel);
        btnAdicionarTarefa.setVisible(visivel);
        pnlAdicionar.revalidate();
        pnlAdicionar.repaint();
        pnlMain.revalidate();
        txtTituloTarefa.putClientProperty("JTextField.placeholderText", "Título");
        if (!visivel) {
            txtTituloTarefa.putClientProperty("JTextField.placeholderText", "Criar uma tarefa...");
        }

    }

    private void recolherSeVazio(){
        Component teclado = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();

        if (teclado == null || SwingUtilities.isDescendingFrom(teclado, pnlAdicionar)){
            return;
        }

        if (camposVazios()){
            definirCamposVisiveis(false);
        }

    }

    private boolean camposVazios(){
        return txtTituloTarefa.getText().isBlank()
        && txtDescricaoTarefa.getText().isBlank()
        && txtTags.getText().isBlank();
        //&& txtTempoTarefa.getText().isBlank();
    }

    private List<String> extrairTags(String texto){
        List<String> tags = new ArrayList<>();

        for (String string: texto.split("[,\\s]+")){
            string = string.replace("#", "").trim().toLowerCase();

            if (!string.isEmpty() && !tags.contains(string)){
                tags.add(string);
            }
        }

        return tags;
    }

    private void adicionarTarefaCampos(){
        String titulo = txtTituloTarefa.getText().trim();
        String descricao = txtDescricaoTarefa.getText().trim();
        LocalDate vencimento = null;
        String textoVencimento = txtTempoTarefa.getText();

        if (!textoVencimento.isBlank()) {
            try {
                DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yy");
                vencimento = LocalDate.parse(txtTempoTarefa.getText(), formatador);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(null, "O formato do prazo está errado. Escreva no formato \"dd/mm/aa\" ou aperte tab para automaticamente preencher.");
            }
        }



        if (titulo.isEmpty() && descricao.isEmpty()){
            return;
        }

        Tarefa tarefa = new Tarefa(titulo, descricao, controlador.proximaOrdem(), vencimento);
        tarefa.setTags(extrairTags(txtTags.getText()));
        controlador.adicionarTarefaAtiva(tarefa);

        txtTituloTarefa.setText("");
        txtDescricaoTarefa.setText("");
        txtTags.setText("");
        txtTempoTarefa.setText("");
        definirCamposVisiveis(false);

        tblTarefas.revalidate();
        tblTarefas.repaint();
    }

    /*private void adicionarTarefa(String texto) {
            Tarefa tarefa = new Tarefa(texto, tarefas.size());
        controlador.adicionarTarefaAtiva(tarefa);
        tblTarefas.revalidate();
        tblTarefas.repaint();
    }*/

    /*private void adicionarTarefa(String texto, LocalDate validade) {
        Tarefa tarefa = new Tarefa(texto, tarefas.size(), validade);
        controlador.adicionarTarefaAtiva(tarefa);
        tblTarefas.revalidate();
        tblTarefas.repaint();
    }*/

    /*private void adicionarTeclasNavageção(){
        Set<AWTKeyStroke> teclasAvançar = new HashSet<>(
            pnlMain.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS)
        );
        Set<AWTKeyStroke> teclasVoltar = new HashSet<>(
                pnlMain.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS)
        );

        teclasAvançar.add(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0));
        teclasVoltar.add(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0));

    }*/

    public JPanel getPnlMain() {
        return this.pnlMain;
    }

    private void createUIComponents() {
        SimpleDateFormat formatarData = new SimpleDateFormat("dd/MM/yy");
        txtTempoTarefa = new JFormattedTextField(formatarData);
        txtTempoTarefa.setValue(new Date());
        txtTempoTarefa.putClientProperty("JTextField.placeholderText", "dd/mm/aa");

        controlador = new TarefaControlador();

        tblTarefas = new JTable(controlador.getTarefaTableModel());
        tblTarefas.getColumnModel().getColumn(0).setMaxWidth(20);
        tblTarefas.setRowHeight(56);
    }

    public TarefaControlador getControlador() {
        return this.controlador;
    }

}

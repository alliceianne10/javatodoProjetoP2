package br.upe.ui;

import br.upe.controller.TarefaControlador;
import br.upe.model.Tarefa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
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
    private JButton btnHelp;
    private List<Tarefa> tarefas;
    private TarefaControlador controlador;

    public TelaPrincipal() {
        super();

        camposFantasmas();

        tarefas = new ArrayList<>();

        btnAdicionarTarefa.addActionListener(e -> {
            adicionarTarefaCampos();
        });

        btnHelp.addActionListener(e -> {
            JFrame frame = new JFrame("Ajuda");
            TelaAjuda telaAjuda = new TelaAjuda();
            frame.setContentPane(telaAjuda.getPnlMain());

            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(pnlMain);
            frame.setVisible(true);
        });

        txtTituloTarefa.addActionListener(e -> {
            btnAdicionarTarefa.doClick();
        });

        chkExibirFinalizadas.addActionListener(e -> {
            boolean selecionado = ((JCheckBox) e.getSource()).isSelected();
            controlador.exibirFinalizadas(selecionado);
        });

        btnExcluirTarefa.addActionListener(e -> {
            int linhaSelecionada = tblTarefas.getSelectedRow();

            if (linhaSelecionada != -1) {
                int confirmacao = JOptionPane.showConfirmDialog(
                        pnlMain,
                        "Deseja realmente excluir a tarefa selecionada?",
                        "Confirmar exclusão",
                        JOptionPane.YES_NO_OPTION
                );

                if (confirmacao == JOptionPane.YES_OPTION) {
                    controlador.removerTarefa(linhaSelecionada);

                    //Limpa a seleçao e força a tabela a se redesenhar na hora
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
        txtTituloTarefa.putClientProperty("JTextField.placeholderText", "Título");
        txtDescricaoTarefa.putClientProperty("JTextField.placeholderText", "Criar uma tarefa...");
        txtTags.putClientProperty("JTextField.placeholderText", "Tags");

        definirCamposVisiveis(false);

        txtDescricaoTarefa.addFocusListener(new FocusAdapter() {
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
        txtTituloTarefa.setVisible(visivel);
        txtTags.setVisible(visivel);
        pnlAdicionar.revalidate();
        pnlAdicionar.repaint();
        pnlMain.revalidate();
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

        if (titulo.isEmpty() && descricao.isEmpty()){
            return;
        }

        Tarefa tarefa = new Tarefa(titulo, descricao, controlador.proximaOrdem());
        tarefa.setTags(extrairTags(txtTags.getText()));
        controlador.adicionarTarefaAtiva(tarefa);

        txtTituloTarefa.setText("");
        txtDescricaoTarefa.setText("");
        txtTags.setText("");
        definirCamposVisiveis(false);

        tblTarefas.revalidate();
        tblTarefas.repaint();
    }
    private void adicionarTarefa(String texto) {
            Tarefa tarefa = new Tarefa(texto, tarefas.size());
        controlador.adicionarTarefaAtiva(tarefa);
        tblTarefas.revalidate();
        tblTarefas.repaint();
    }

    private void adicionarTarefa(String texto, LocalDate validade) {
        Tarefa tarefa = new Tarefa(texto, tarefas.size(), validade);
        controlador.adicionarTarefaAtiva(tarefa);
        tblTarefas.revalidate();
        tblTarefas.repaint();
    }

    private void adicionarTeclasNavageção(){
        Set<AWTKeyStroke> teclasAvançar = new HashSet<>(
            pnlMain.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS)
        );
        Set<AWTKeyStroke> teclasVoltar = new HashSet<>(
                pnlMain.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS)
        );

        teclasAvançar.add(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0));
        teclasVoltar.add(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0));

    }

    public JPanel getPnlMain() {
        return this.pnlMain;
    }

    private void createUIComponents() {
        SimpleDateFormat formatar = new SimpleDateFormat("dd/MM/yy HH:mm");
        txtTempoTarefa = new JFormattedTextField(formatar);
        txtTempoTarefa.setValue(new Date());
        txtTempoTarefa.putClientProperty("JTextField.placeholderText", "dd/mm/aa hh:MM");

        controlador = new TarefaControlador();

        tblTarefas = new JTable(controlador.getTarefaTableModel());
        tblTarefas.getColumnModel().getColumn(0).setMaxWidth(20);
        tblTarefas.setRowHeight(56);
    }

    public TarefaControlador getControlador() {
        return this.controlador;
    }

}

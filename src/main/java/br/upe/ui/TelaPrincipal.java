package br.upe.ui;

import br.upe.controller.TarefaControlador;
import br.upe.model.Tarefa;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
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
    private JPanel pnlFiltro;
    private List<Tarefa> tarefas;
    private TarefaControlador controlador;
    private static final String TODAS = "Todas as tags";
    private JComboBox<String> cmbFiltroTags;
    private boolean atualizandoFiltro = false;
    private int linhaEmEdicao = -1;
    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yy");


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

                    linhaEmEdicao = -1;
                    btnAdicionarTarefa.setText("Adicionar");
                    txtTituloTarefa.setText("");
                    txtDescricaoTarefa.setText("");
                    txtTags.setText("");
                    txtTempoTarefa.setText("");
                    definirCamposVisiveis(false); //Recolhe os campos de tela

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
                        controlador.removerTarefa(linhasSelecionada[i]);
                    }

                    linhaEmEdicao = -1;
                    btnAdicionarTarefa.setText("Adicionar");
                    txtTituloTarefa.setText("");
                    txtDescricaoTarefa.setText("");
                    txtTags.setText("");
                    txtTempoTarefa.setText("");
                    definirCamposVisiveis(false);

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

        txtTempoTarefa.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK), "preencherHoje");
        txtTempoTarefa.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK), "preencherAmanha");
        txtTempoTarefa.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK), "preencherProximaSemana");
        txtTempoTarefa.getActionMap().put("preencherHoje", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                txtTempoTarefa.setText(LocalDate.now().format(formatador));
            }
        });
        txtTempoTarefa.getActionMap().put("preencherAmanha", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                txtTempoTarefa.setText(LocalDate.now().plusDays(1).format(formatador));
            }
        });
        txtTempoTarefa.getActionMap().put("preencherProximaSemana", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent actionEvent) {
                txtTempoTarefa.setText(LocalDate.now().plusDays(7).format(formatador));
            }
        });

        tblTarefas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int linha = tblTarefas.rowAtPoint(e.getPoint());
                int coluna = tblTarefas.columnAtPoint(e.getPoint());

                if (linha == -1) {
                    tblTarefas.clearSelection();
                    tblTarefas.requestFocusInWindow();
                    return;
                }

                if (coluna == 1) {
                    carregarTarefaParaEdicao(linha);
                }
            }
        });

        configurarFiltroTags();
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
            this.linhaEmEdicao = -1;
            btnAdicionarTarefa.setText("Adicionar");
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

    private boolean dataValida(String texto) {
        try {
            LocalDate.parse(texto.trim(), formatador);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void carregarTarefaParaEdicao(int linha) {
        Tarefa tarefa = controlador.getTarefaTableModel().getTarefasVisiveis().get(linha);

        txtTituloTarefa.setText(tarefa.getTitulo() != null ? tarefa.getTitulo() : "");
        txtDescricaoTarefa.setText(tarefa.getDescricao() != null ? tarefa.getDescricao() : "");
        txtTags.setText(tarefa.getTags() != null ? String.join(" ", tarefa.getTags()) : "");

        if (tarefa.getDataVencimento() != null) {
            DateTimeFormatter formator = DateTimeFormatter.ofPattern("dd/MM/yy");
            txtTempoTarefa.setText(tarefa.getDataVencimento().format(formator));
        } else {
            txtTempoTarefa.setText("");
        }

        this.linhaEmEdicao = linha;
        btnAdicionarTarefa.setText("Salvar");
        definirCamposVisiveis(true);
    }

//    private void adicionarTarefaCampo(){
//        String titulo = txtTituloTarefa.getText().trim();
//        String descricao = txtDescricaoTarefa.getText().trim();
//        LocalDate vencimento = null;
//        String textoVencimento = txtTempoTarefa.getText();
//
//        if ()
//    }


    private void configurarFiltroTags(){
        cmbFiltroTags.addActionListener(e -> {
            if (atualizandoFiltro){
                return;
            }

            String selecionada = (String) cmbFiltroTags.getSelectedItem();
            controlador.filtrarPorTag(obterTagParaFiltro(selecionada));
            tblTarefas.clearSelection();
        });

        controlador.getTarefaTableModel().addTableModelListener(e -> atualizandoOpcoesFiltros());
        atualizandoOpcoesFiltros();
    }

    private String obterTagParaFiltro(String tag) {
        if (tag == null || TODAS.equals(tag)) {
            return null;
        }
        return tag;
    }

    private void atualizandoOpcoesFiltros(){
        Object atual = cmbFiltroTags.getSelectedItem();
        atualizandoFiltro = true;

        cmbFiltroTags.removeAllItems();
        cmbFiltroTags.addItem(TODAS);

        for (String tags : controlador.getTarefaTableModel().getTagsExistentes()) {
            cmbFiltroTags.addItem(tags);
        }

        if (atual != null) {
            cmbFiltroTags.setSelectedItem(atual);
        }

        boolean manteve = atual != null && atual.equals(cmbFiltroTags.getSelectedItem());
        atualizandoFiltro = false;

        if (atual != null && !manteve) {
            controlador.filtrarPorTag(null);
        }
    }

    private void adicionarTarefaCampos(){
        String titulo = txtTituloTarefa.getText().trim();
        String descricao = txtDescricaoTarefa.getText().trim();
        LocalDate vencimento = null;
        String textoVencimento = txtTempoTarefa.getText();

        if (!textoVencimento.isBlank()) {
            try {
                vencimento = LocalDate.parse(txtTempoTarefa.getText(), formatador);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(null, "O formato do prazo está errado. Escreva no formato \"dd/mm/aa\" com uma data correta ou aperte tab para automaticamente preencher.");
                return;
            }
        }

        if (titulo.isEmpty() && descricao.isEmpty()){
            JOptionPane.showMessageDialog(null, "Adicione pelo menos um nome ou uma descriçao.");
            return;
        }

        if (titulo.length() > 90 && descricao.length() > 90) {
            JOptionPane.showMessageDialog(null, "O titulo e descriçao devem ter menos que 90 caracteres");
            return;
        }

        List<String> tags = extrairTags(txtTags.getText());

        if (linhaEmEdicao == -1) {
            Tarefa tarefa = new Tarefa(titulo, descricao, controlador.proximaOrdem(), vencimento);
            tarefa.setTags(extrairTags(txtTags.getText()));
            controlador.adicionarTarefaAtiva(tarefa);
        } else {
            controlador.editarTarefa(linhaEmEdicao, titulo, descricao, tags, vencimento);
            linhaEmEdicao = -1;
            btnAdicionarTarefa.setText("Adicionar");
        }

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
        tblTarefas.setTableHeader(null);
        tblTarefas.setFillsViewportHeight(true);
        tblTarefas.getColumnModel().getColumn(0).setMaxWidth(20);
        tblTarefas.setRowHeight(56);
    }

    public TarefaControlador getControlador() {
        return this.controlador;
    }

}

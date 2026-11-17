package br.upe.ui;

import br.upe.controller.TarefaControlador;
import br.upe.model.Tarefa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;


public class TelaPrincipal {
    private JPanel pnlMain;
    private JTextField txtNomeTarefa;
    private JButton btnAdicionarTarefa;
    private JPanel pnlAdicionar;
    private JTable tblTarefas;
    private JCheckBox chkExibirFinalizadas;
    private JFormattedTextField txtTempoTarefa;
    private JTextField txtDescricaoTarefa;
    private JTextField textField1;
    private JButton btnHelp;
    private List<Tarefa> tarefas;
    private TarefaControlador controlador;

    public TelaPrincipal() {
        super();

        tarefas = new ArrayList<>();

        btnAdicionarTarefa.addActionListener(e -> {
            adicionarTarefa(txtNomeTarefa.getText());
            txtNomeTarefa.setText("");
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

        txtNomeTarefa.addActionListener(e -> {
            btnAdicionarTarefa.doClick();
        });

        chkExibirFinalizadas.addActionListener(e -> {
            boolean selecionado = ((JCheckBox) e.getSource()).isSelected();
            controlador.exibirFinalizadas(selecionado);
        });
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
    }

    public TarefaControlador getControlador() {
        return this.controlador;
    }

}

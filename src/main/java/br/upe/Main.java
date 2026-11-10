package br.upe;

import br.upe.ui.TelaPrincipal;
import com.formdev.flatlaf.FlatIntelliJLaf;


import javax.swing.*;

public class    Main {
    public static void main(String[] args) {
        try {
            FlatIntelliJLaf.setup();
        } catch (Exception ex) {
            System.err.println("Não foi possível carregar o tema visual.");
        }
        TelaPrincipal telaPrincipal = new TelaPrincipal();

        JFrame frame = new JFrame("ToDo");
        frame.setContentPane(telaPrincipal.getPnlMain());
        frame.pack();
        frame.setVisible(true);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }
}
package br.upe;

import br.upe.ui.TelaPrincipal;
import com.formdev.flatlaf.FlatIntelliJLaf;


import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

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

        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                telaPrincipal.getControlador().salvar();
                frame.dispose();
                System.exit(0);
            }
        });
        frame.pack();
        frame.setVisible(true);

        //essa linha de baixo encerrava o programa sem salvar os dados por isso deve ser retirada!!!
        //frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }
}
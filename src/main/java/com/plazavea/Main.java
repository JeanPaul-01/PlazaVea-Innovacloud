package com.plazavea;

import com.plazavea.presentacion.VistaEscritorio;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se conserva el Look & Feel predeterminado si el sistema no lo admite.
            }
            new VistaEscritorio().setVisible(true);
        });
    }
}

package com.tpv;

import com.tpv.config.FirebaseInitializer;
import com.tpv.ui.LoginFrame;
import javax.swing.*;

public class TPVRestaurante {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            FirebaseInitializer.init();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al iniciar la conexión con Firebase:\n" + e.getMessage(),
                    "Error de inicio",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

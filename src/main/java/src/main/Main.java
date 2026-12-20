package src.main;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import src.assets.AssetCatalog;
import src.audio.AudioBus;

public class Main {
    public static void main(String[] args) {
        try {
            AssetCatalog.preload();
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, e.getMessage()));
            return;
        }
        var audio = AudioBus.open();
        SwingUtilities.invokeLater(() -> new DragonSmashBall(audio));
    }
}

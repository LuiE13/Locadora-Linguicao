package Vizualizacao;

import javax.swing.*;
import java.awt.*;

public class UIManagerClass {
    public UIManagerClass(){
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // se o Nimbus não existir, segue com o visual padrão
        }
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif",Font.BOLD, 14));
        UIManager.put("OptionPane.buttonOrientation", SwingConstants.CENTER);
        UIManager.put("nimbusBase", new Color(0x1A5FB4));          // main color of buttons/controls
        UIManager.put("nimbusBlueGrey", new Color(0x6C7A89));      // secondary tones
        UIManager.put("control", new Color(0x59785B));             // background of dialogs/panels
        UIManager.put("text", new Color(0x222222));                // text color
        UIManager.put("nimbusFocus", new Color(0xFFC107));         // focus ring on the selected button
        UIManager.put("nimbusSelectionBackground", new Color(0x1A5FB4));
    }

}

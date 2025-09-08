/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import javax.swing.JFrame;

/**
 *
 * @author SHANICEWONG
 */
public class Guest {

    public static void openOnCommand(JFrame currentFrame, JFrame targetFrame) {
        targetFrame.setVisible(true);
        targetFrame.setLocationRelativeTo(null);
        if (currentFrame != null) {
            currentFrame.dispose(); 
        }
    }

    // === Translator fields ===
        private javax.swing.JComboBox<String> cboLang;

        private enum Lang { EN, MLY, ZH }
        private Lang currentLang = Lang.EN;

}


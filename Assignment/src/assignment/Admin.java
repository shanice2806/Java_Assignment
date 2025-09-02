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
public final class Admin {
    
    //HOME
    public static void home (JFrame currentFrame) {
        Admin_GUI home = new Admin_GUI();
        home.setVisible(true);
        home.setLocationRelativeTo(null); 
        currentFrame.dispose(); 
    }

    //LOG OUT
    public static void logout(JFrame currentFrame) {
        page login = new page();
        login.setVisible(true);
        login.setLocationRelativeTo(null); 
        currentFrame.dispose();
    }

    //OPEN SCREEN
    public static void openscreen(String choice) {
        switch (choice) {
            case "Assistance":
                new Admin_Assistance_GUI().setVisible(true);
                break;
            case "Manage Inventory":
                new Admin_Manage_Inventory_GUI().setVisible(true);
                break;
            case "Stock Report":
                new Admin_Stock_Report_GUI().setVisible(true);
                break;
            case "Hospital Information":
                new Admin_Ammend_Hospital_Information_GUI().setVisible(true);
                break;
            case "Healthcare Program":
                new Admin_Healthcare_Program_GUI().setVisible(true);
                break;
            case "Ward Bed Availability":
                new Admin_Ward_Bed_GUI().setVisible(true);
                break;
            case "Manage User":
                new Admin_Manage_User_GUI().setVisible(true);
                break;
        }
    }

    
    //OPEN SCREEN (Button)
    public static void openoncommand(JFrame currentFrame, JFrame targetFrame) {
        targetFrame.setVisible(true);
        targetFrame.setLocationRelativeTo(null);
        if (currentFrame != null) {
            currentFrame.dispose(); 
        }
    }

}


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package simuladorfs;

import Modelo.Archivo;
import Modelo.Bloque;
import Modelo.Directorio;
import Modelo.Disco;
import Modelo.Proceso;
import Modelo.Cola;
import Interfaz.mainGUI;
/**
 *
 * @author alexp
 */
public class main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
       javax.swing.SwingUtilities.invokeLater(() -> {
        mainGUI ventana = new mainGUI();   // crea la ventana
        ventana.setVisible(true);          // la muestra
    });
    }
            
        
 }
    


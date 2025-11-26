/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Modelo.Disco;
/**
 *
 * @author alexp
 */
public class ColaProcesos {
    private Proceso [] procesos;
    private int count;
    private String politica;
    private Disco disco;
    
    
    
    public ColaProcesos(int capacidad, Disco disco){
        this.procesos=new Proceso[capacidad];
        this.count=0;
        this.politica="FIFO";
        this.disco=disco;
                
    }
    
    public boolean agregarProceso(Proceso p){
        if (count <procesos.length){
            procesos[count++]=p;
            p.setEstado(Proceso.Estado.LISTO);
            return true;
        }
        return false;
    }
    public Proceso obtenerSiguiente(){
        if (count==0) return null;
        switch(politica){
           case "FIFO": return fifo();
            case "SSTF": return sstf();
            case "SCAN": return scan();
            case "C-SCAN": return cscan();
            default: return fifo(); 
        }
    }
    
    private Proceso fifo() {
        // El primero en llegar es el primero en ser atendido
        Proceso siguiente = procesos[0];
        // Eliminar el proceso de la cola (desplazar los demás)
        for (int i = 0; i < count - 1; i++) {
            procesos[i] = procesos[i + 1];
        }
        procesos[--count] = null;
        return siguiente;
    }
    
    private Proceso sstf() {
        // Shortest Seek Time First: atiende el proceso más cercano al cabezal actual
        // Necesitamos el cabezal del disco (asumimos que el disco tiene un cabezal)
        int cabezal = disco.getCabezal(); // Necesitamos agregar un cabezal en la clase Disco
        int indiceMejor = 0;
        int menorDistancia = Integer.MAX_VALUE;

        for (int i = 0; i < count; i++) {
            int bloque = procesos[i].getBloqueObjetivo();
            if (bloque == -1) continue; // Si no tiene bloque objetivo, no se puede usar SSTF
            int distancia = Math.abs(bloque - cabezal);
            if (distancia < menorDistancia) {
                menorDistancia = distancia;
                indiceMejor = i;
            }
        }

        Proceso siguiente = procesos[indiceMejor];
        // Eliminar el proceso de la cola
        for (int i = indiceMejor; i < count - 1; i++) {
            procesos[i] = procesos[i + 1];
        }
        procesos[--count] = null;
        return siguiente;
    }
    
    private Proceso scan() {
        // SCAN: el cabezal se mueve en una dirección y atiende las solicitudes en su camino
        // Luego cambia de dirección cuando llega al extremo
        // Asumimos que el disco tiene un cabezal y conoce los límites (0 a n-1)
        int cabezal = disco.getCabezal();
        boolean direccion = disco.getDireccion(); // true para arriba (aumentando), false para abajo (disminuyendo)
        int indiceMejor = -1;
        int menorDistancia = Integer.MAX_VALUE;

        for (int i = 0; i < count; i++) {
            int bloque = procesos[i].getBloqueObjetivo();
            if (bloque == -1) continue;
            int distancia = bloque - cabezal;
            if (direccion) {
                if (distancia >= 0 && distancia < menorDistancia) {
                    menorDistancia = distancia;
                    indiceMejor = i;
                }
            } else {
                if (distancia <= 0 && Math.abs(distancia) < menorDistancia) {
                    menorDistancia = Math.abs(distancia);
                    indiceMejor = i;
                }
            }
        }

        if (indiceMejor == -1) {
            // No hay procesos en la dirección actual, cambiar dirección
            disco.setDireccion(!direccion);
            return scan(); // Llamada recursiva con nueva dirección
        }

        Proceso siguiente = procesos[indiceMejor];
        for (int i = indiceMejor; i < count - 1; i++) {
            procesos[i] = procesos[i + 1];
        }
        procesos[--count] = null;
        return siguiente;
    }
    
     private Proceso cscan() {
        // C-SCAN: el cabezal se mueve en una dirección (generalmente aumentando) y cuando llega al final, 
        // vuelve al principio y continúa
        int cabezal = disco.getCabezal();
        int indiceMejor = -1;
        int menorDistancia = Integer.MAX_VALUE;

        for (int i = 0; i < count; i++) {
            int bloque = procesos[i].getBloqueObjetivo();
            if (bloque == -1) continue;
            int distancia = bloque - cabezal;
            if (distancia >= 0 && distancia < menorDistancia) {
                menorDistancia = distancia;
                indiceMejor = i;
            }
        }

        if (indiceMejor == -1) {
            // No hay procesos por delante, entonces atiende el más cercano al principio
            for (int i = 0; i < count; i++) {
                int bloque = procesos[i].getBloqueObjetivo();
                if (bloque == -1) continue;
                int distancia = bloque; // distancia desde el inicio (0)
                if (distancia < menorDistancia) {
                    menorDistancia = distancia;
                    indiceMejor = i;
                }
            }
        }

        if (indiceMejor == -1) return null; // No hay procesos

        Proceso siguiente = procesos[indiceMejor];
        for (int i = indiceMejor; i < count - 1; i++) {
            procesos[i] = procesos[i + 1];
        }
        procesos[--count] = null;
        return siguiente;
    }
     
    public Proceso[] listarProcesos() {
        return procesos; // o el arreglo que estés usando internamente
    }

    
    
    public void setProcesos(Proceso[] procesos) {
        this.procesos = procesos;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void setPolitica(String politica) {
        this.politica = politica;
    }

    public void setDisco(Disco disco) {
        this.disco = disco;
    }

    public Proceso[] getProcesos() {
        return procesos;
    }

    public int getCount() {
        return count;
    }

    public String getPolitica() {
        return politica;
    }

    public Disco getDisco() {
        return disco;
    }
    
    
    
    
    
}

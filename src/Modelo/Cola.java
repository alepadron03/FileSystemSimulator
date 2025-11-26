/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author alexp
 */
public class Cola {
    private final Proceso[] cola;

   

   
    private int head = 0;
    private int tail = 0;
    private int size = 0;

    public Cola(int capacity) {
        this.cola = new Proceso[capacity];
    }
    
    public boolean encolar(Proceso p) {
        if (size == cola.length) return false;
        cola[tail] = p;
        tail = (tail + 1) % cola.length;
        size++;
        return true;
    }
    
    public Proceso desencolar() {
        if (size == 0) return null;
        Proceso p = cola[head];
        cola[head] = null;
        head = (head + 1) % cola.length;
        size--;
        return p;
    }
    
     public Proceso[] getCola() {
        return cola;
    }

    public int getHead() {
        return head;
    }

    public int getTail() {
        return tail;
    }

    public int getSize() {
        return size;
    }
    
     public void setHead(int head) {
        this.head = head;
    }

    public void setTail(int tail) {
        this.tail = tail;
    }

    public void setSize(int size) {
        this.size = size;
    }
    
    
}

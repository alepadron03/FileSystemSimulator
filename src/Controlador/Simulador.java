/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;
import Modelo.Archivo;
import Modelo.Directorio;
import Modelo.Disco;
import Modelo.Proceso;
import Modelo.Cola;
/**
 *
 * @author alexp
 */
//public class Simulador {
//
//    
//    private final Disco disco;
//    private final Directorio raiz;
//    private final Cola cola;
//    private int proximoIdProceso = 1;
//    
//    public Simulador(int cantidadBloques, int maxSubdirsPorDirectorio, int maxArchivosPorDirectorio, int capacidadCola) {
//        this.disco = new Disco(cantidadBloques);
//        // crear directorio raíz; su padre es null
//        this.raiz = new Directorio("root", null, maxSubdirsPorDirectorio, maxArchivosPorDirectorio);
//        this.cola = new Cola(capacidadCola);
//    }
//    
//    // Crear solicitud de crear archivo: encola un proceso con la operación completa
//    public boolean solicitarCrearArchivo(String ruta, String nombre, int tamanioBloques, String propietario, boolean publico) {
//        // validaciones mínimas: tamaño positivo
//        if (tamanioBloques <= 0) return false;
//        // construir cadena de operación
//        String op = "CREAR " + ruta + " " + nombre + " " + tamanioBloques + " " + propietario + " " + (publico ? "1" : "0");
//        Proceso p = new Proceso("P" + (proximoIdProceso++), op, propietario);
//        p.setEstado(Proceso.Estado.LISTO);
//        return cola.encolar(p);
//    }
//    
//    // Solicitar eliminar archivo
//    public boolean solicitarEliminarArchivo(String ruta, String nombre, String solicitante) {
//        String op = "ELIMINAR " + ruta + " " + nombre;
//        Proceso p = new Proceso("P" + (proximoIdProceso++), op, solicitante);
//        p.setEstado(Proceso.Estado.LISTO);
//        return cola.encolar(p);
//    }
//    
//    // Solicitar leer archivo
//    public boolean solicitarLeerArchivo(String ruta, String nombre, String solicitante) {
//        String op = "LEER " + ruta + " " + nombre;
//        Proceso p = new Proceso("P" + (proximoIdProceso++), op, solicitante);
//        p.setEstado(Proceso.Estado.LISTO);
//        return cola.encolar(p);
//    }
//    
//    public String ejecutarSiguienteProceso() {
//        Proceso p = cola.desencolar();
//        if (p == null) return "No hay procesos en la cola.";
//
//        p.setEstado(Proceso.Estado.EJECUTANDO);
//        String op = p.getOperacion();
//        String[] partes = op.split(" ");
//        if (partes.length == 0) {
//            p.setEstado(Proceso.Estado.TERMINADO);
//            return p.getId() + ": operación inválida.";
//        }
//        String comando = partes[0];
//        try {
//            if ("CREAR".equalsIgnoreCase(comando)) {
//                // formato esperado: CREAR ruta nombre tamanio propietario publicoFlag
//                if (partes.length < 6) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": parámetros insuficientes para CREAR.";
//                }
//                String ruta = partes[1];
//                String nombre = partes[2];
//                int tamanio = Integer.parseInt(partes[3]);
//                String propietario = partes[4];
//                boolean publico = "1".equals(partes[5]);
//
//                // crear archivo en memoria (sin primerBloque aún)
//                Archivo a = new Archivo(nombre, tamanio, propietario, publico);
//
//                // buscar directorio destino
//                Directorio dir = resolverRutaSimple(ruta);
//                if (dir == null) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": directorio no encontrado -> " + ruta;
//                }
//
//                // validar espacio en disco
//                if (disco.contarLibres() < tamanio) {
//                    p.setEstado(Proceso.Estado.BLOQUEADO);
//                    return p.getId() + ": espacio insuficiente en disco, proceso bloqueado.";
//                }
//
//                // intentar asignar bloques encadenados
//                int primer = disco.asignarBloquesEncadenados(tamanio, nombre);
//                if (primer == -1) {
//                    p.setEstado(Proceso.Estado.BLOQUEADO);
//                    return p.getId() + ": error al asignar bloques, proceso bloqueado.";
//                }
//
//                // fijar primerBloque en el archivo y agregar al directorio
//                a.setPrimerBloque(primer);
//                boolean agregado = dir.agregarArchivo(a);
//                if (!agregado) {
//                    // si no se pudo agregar al directorio, liberar la cadena y fallar
//                    disco.liberarCadena(primer);
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": directorio lleno, operación revertida.";
//                }
//
//                p.setEstado(Proceso.Estado.TERMINADO);
//                return p.getId() + ": archivo '" + nombre + "' creado; primer bloque=" + primer;
//            }
//            else if ("ELIMINAR".equalsIgnoreCase(comando)) {
//                // formato: ELIMINAR ruta nombre
//                if (partes.length < 3) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": parámetros insuficientes para ELIMINAR.";
//                }
//                String ruta = partes[1];
//                String nombre = partes[2];
//
//                Directorio dir = resolverRutaSimple(ruta);
//                if (dir == null) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": directorio no encontrado -> " + ruta;
//                }
//
//                Archivo a = dir.buscarArchivo(nombre);
//                if (a == null) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": archivo no encontrado -> " + nombre;
//                }
//
//                int primer = a.getPrimerBloque();
//                if (primer >= 0) disco.liberarCadena(primer);
//                boolean removed = dir.removerArchivo(nombre);
//                p.setEstado(Proceso.Estado.TERMINADO);
//                return p.getId() + ": archivo '" + nombre + "' eliminado; bloques liberados=" + (primer >= 0 ? "si" : "no");
//            }
//            else if ("LEER".equalsIgnoreCase(comando)) {
//                // formato: LEER ruta nombre
//                if (partes.length < 3) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": parámetros insuficientes para LEER.";
//                }
//                String ruta = partes[1];
//                String nombre = partes[2];
//
//                Directorio dir = resolverRutaSimple(ruta);
//                if (dir == null) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": directorio no encontrado -> " + ruta;
//                }
//
//                Archivo a = dir.buscarArchivo(nombre);
//                if (a == null) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": archivo no encontrado -> " + nombre;
//                }
//
//                int primer = a.getPrimerBloque();
//                if (primer < 0) {
//                    p.setEstado(Proceso.Estado.TERMINADO);
//                    return p.getId() + ": archivo tiene primerBloque = -1, nada que leer.";
//                }
//
//                int[] cadena = disco.obtenerCadenaIndices(primer);
//                // simulación: devolver lista de bloques leídos
//                StringBuilder sb = new StringBuilder();
//                sb.append(p.getId()).append(": LEYENDO '").append(nombre).append("' bloques: ");
//                for (int i = 0; i < cadena.length; i++) {
//                    if (i > 0) sb.append(",");
//                    sb.append(cadena[i]);
//                }
//                p.setEstado(Proceso.Estado.TERMINADO);
//                return sb.toString();
//            }
//            else {
//                p.setEstado(Proceso.Estado.TERMINADO);
//                return p.getId() + ": comando desconocido -> " + comando;
//            }
//        } catch (Exception ex) {
//            p.setEstado(Proceso.Estado.TERMINADO);
//            return p.getId() + ": excepción durante ejecución -> " + ex.getMessage();
//        }
//    }
//    // Resolver ruta sencilla: "/" devuelve root; "/subdir" devuelve subdirectorio inmediato con ese nombre.
//    // Extiende este método si quieres rutas más complejas.
//    private Directorio resolverRutaSimple(String ruta) {
//        if (ruta == null) return null;
//        ruta = ruta.trim();
//        if ("/".equals(ruta) || "root".equals(ruta)) return raiz;
//        // ruta esperada: "/nombre"
//        if (ruta.startsWith("/")) {
//            String nombre = ruta.substring(1);
//            if (nombre.isEmpty()) return raiz;
//            return raiz.buscarSubdirectorio(nombre);
//        }
//        // si no empieza con '/', interpretar como nombre directo
//        return raiz.buscarSubdirectorio(ruta);
//    }
//    public Disco getDisco() {
//        return disco;
//    }
//
//    public Directorio getRaiz() {
//        return raiz;
//    }
//
//    public Cola getCola() {
//        return cola;
//    }
//
//    public int getProximoIdProceso() {
//        return proximoIdProceso;
//    }
//}
//



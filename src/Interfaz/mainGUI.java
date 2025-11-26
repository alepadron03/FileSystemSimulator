/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Interfaz;

import Modelo.Directorio;
import Modelo.Disco;
import Modelo.Bloque;
import Modelo.Archivo;
import Modelo.SistemaArchivos;
import Modelo.Proceso;
import Modelo.Usuario;
import javax.swing.tree.TreePath;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.*;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Set;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeSelectionModel;
import java.awt.Color;
import java.io.File;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.*;

/**
/**
 *
 * @author alexp
 */
public class mainGUI extends javax.swing.JFrame {
//    private final Simulador sim;
    private final int bloquesTotales;
    private String[] discoLabels;
    private Color[] discoColors;
    private SistemaArchivos sistema;
    private boolean cambioInterno = false;
    
    
    
    
 
    /**
     * Creates new form mainGUI
     */
    public mainGUI() {
        this.bloquesTotales=36;
        sistema = new SistemaArchivos();
        sistema.setUsuarioActual(new Usuario("admin", Usuario.Rol.ADMIN));
        initComponents();
        ;
        sistema.setUsuarioActual(new Usuario("usuario", Usuario.Rol.USUARIO));
        chkAdmin.setSelected(false);
        
        actualizarUIPorRol(Usuario.Rol.USUARIO);
        
        chkAdmin.addItemListener(e ->{
            if (cambioInterno) return;
            if (chkAdmin.isSelected()){
                JPasswordField pwd = new JPasswordField();
                int option = JOptionPane.showConfirmDialog(this, pwd,
                "Ingrese la contraseña de administrador",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
                
                if(option == JOptionPane.OK_OPTION){
                    String password = new String(pwd.getPassword());
                    if(password.equals("1234")){
                        sistema.setUsuarioActual(new Usuario("admin", Usuario.Rol.ADMIN));
                        cambioInterno=true;
                        
                        actualizarUIPorRol(Usuario.Rol.ADMIN);
                        cambioInterno = false;
                    }else{
                        JOptionPane.showMessageDialog(this,
                        "Contraseña incorrecta. Se mantiene en modo Usuario.",
                        "Acceso denegado",
                        JOptionPane.ERROR_MESSAGE);
                    chkAdmin.setSelected(false);
                    sistema.setUsuarioActual(new Usuario("usuario", Usuario.Rol.USUARIO));
                    actualizarUIPorRol(Usuario.Rol.USUARIO);
                    }
                }else{
                    sistema.setUsuarioActual(new Usuario("usuario", Usuario.Rol.USUARIO));
                     actualizarUIPorRol(Usuario.Rol.USUARIO);
                }
            }
            
        });
       
       
        
        //para el boton de crear archivos 
       
        

      
        //inicializando el jtree
        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(sistema.getRaiz());
        
        fileSystemTree.setModel(new DefaultTreeModel(rootNode));
        //jtree
        fileSystemTree.setPreferredSize(new Dimension(280, 500));
        fileSystemTree.setMinimumSize(new Dimension (250,400));
        
        //tabla de asignacion (dentro del jscrollpanel)
        
        assignmentTable.setPreferredSize(new Dimension (600, 220));
        assignmentTable.setMinimumSize(new Dimension(500,180));
        assignmentTab.setFillsViewportHeight(true);
        assignmentTab.setPreferredScrollableViewportSize(new Dimension(600, 220));
        //panel de bloques storage panel;
        
        StoragePanel.setPreferredSize(new Dimension(600, 260));
        StoragePanel.setMinimumSize(new Dimension(500,150));
        
        // cola de procesos 
        processPanel.setPreferredSize(new Dimension(600, 180));
        processPanel.setMinimumSize(new Dimension(500, 150));
        
        //split entre tabla y disco
        
        upperRightSplit.setDividerLocation(250);
        upperRightSplit.setResizeWeight(0.6);
        upperRightSplit.setContinuousLayout(true);
        
        // 🔀 Split entre (tabla+disco) y procesos
        rightSplitPane.setDividerLocation(500);
        rightSplitPane.setResizeWeight(0.8);
        rightSplitPane.setContinuousLayout(true);
        
        // 🔀 Split principal entre árbol y panel derecho
        mainSplitPane.setDividerLocation(280);
        mainSplitPane.setResizeWeight(0.0);
        mainSplitPane.setContinuousLayout(true);
        
        processScrollPane.setPreferredSize(new Dimension(600, 180));
        processScrollPane.setMinimumSize(new Dimension(500, 150));
        processList.setPreferredSize(new Dimension(580, 160)); // si usas JList
        processList.setVisibleRowCount(8);
        
        
        
        
        setSize(1000, 700);               // tamaño inicial en píxeles
        setLocationRelativeTo(null);      // centra la ventana en pantalla
        setResizable(true);               // permitir redimensionar
        
        
    
        
     
        
    }
    
    
    
    
    private String obtenerRutaCompleta(DefaultMutableTreeNode node){
        if(node ==null) return "";
        
        //primero se cuenta cuantos nodos hay en la ruta
        
        int count=0;
        DefaultMutableTreeNode current=node;
        while(current!=null){
            count ++;
            current=(DefaultMutableTreeNode) current.getParent();
            
        }
        
        //crea arreglo para almacenar los nombre
        
        String[] partes = new String[count];
        current=node;
        
        //lena el arreglo desde el final hacia el inicio
        
        for (int i = count -1 ; i >=0; i--) {
            Object userObject=current.getUserObject();
            
            System.out.println("debug obtenerRutaCompleta- Tipo objeto: " + userObject.getClass().getSimpleName() + ",Valor: " + userObject);
            
            if(userObject instanceof Directorio){
                partes[i] = ((Directorio) userObject).getNombre();
                
            }else if(userObject instanceof Archivo){
                partes[i] = ((Archivo) userObject).getNombre();
                
            }else{
                String nombreCompleto=userObject.toString();
                if(nombreCompleto.contains("(")){
                    partes[i]=nombreCompleto.substring(0, nombreCompleto.indexOf("("));
                }else{
                    partes[1]=nombreCompleto;
                }
                
            }
            current=(DefaultMutableTreeNode) current.getParent();
        }
        
         
            
        
        String rutaCompleta="";
        for (int i = 0; i < count; i++) {
            if( i >0) rutaCompleta +="/";
            rutaCompleta +=partes[i];
        }
        System.out.println("debug - ruta construida");
        return rutaCompleta;
    
        
    }
    
    
    public class CrearArchivoDialog extends JDialog{
        private JTextField txtNombre;
        private JTextField txtBloques;
        private JLabel lblAdvertencia;
        private JComboBox<String> comboDirectorios;
        private boolean confirmado = false;
        private int bloquesDisponibles;
        public String nombre;
        public int bloques;
        public String directorio;
        
        public CrearArchivoDialog(JFrame parent, String[] rutasDisponibles, int bloquesDisponible) {
            super(parent, "Crear Archivo", true);
            this.bloquesDisponibles=bloquesDisponibles;
            setLayout(new GridLayout(4, 2));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 10, 5, 10); // espaciado
            gbc.fill = GridBagConstraints.HORIZONTAL;

            txtNombre = new JTextField(13);
            txtBloques = new JTextField(13);
            comboDirectorios = new JComboBox<>(rutasDisponibles);
            
            lblAdvertencia=new JLabel(" ", SwingConstants.CENTER);
            lblAdvertencia.setForeground(Color.red);
            lblAdvertencia.setFont(new Font("Arial" , Font.BOLD,11));
            gbc.gridx = 0; gbc.gridy = 0;
            add(new JLabel("Nombre del archivo: "), gbc);
            gbc.gridx = 1;
            add(txtNombre, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            add(new JLabel("Tamaño en bloques: "), gbc);
            gbc.gridx = 1;
            add(txtBloques, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            add(new JLabel("Directorio destino: "), gbc);
            gbc.gridx = 1;
            add(comboDirectorios, gbc);
            
            add(lblAdvertencia);
            add(comboDirectorios);

            JButton btnAceptar = new JButton("Aceptar");
            btnAceptar.addActionListener(e -> {
                try{
                    nombre = txtNombre.getText().trim();

                    bloques = Integer.parseInt(txtBloques.getText().trim());
                    if(bloques <= 0 || bloques > bloquesDisponibles){
                        JOptionPane.showMessageDialog(this,"El tamaño de bloques no es válido.\n" +
                        
                        JOptionPane.ERROR_MESSAGE );
                        return;
                    }
                    directorio = (String) comboDirectorios.getSelectedItem();
                    confirmado = true;
                    dispose();
                    
                }catch(NumberFormatException ex){
                    JOptionPane.showMessageDialog(this,"Debe ingresar un número válido en tamaño de bloques.",
                    "Error de entrada",
                    JOptionPane.ERROR_MESSAGE );
                }
     
            });
            add(new JLabel());
            add(btnAceptar);
            
            txtBloques.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) { validarBloques(); }
                public void removeUpdate(DocumentEvent e) { validarBloques(); }
                public void insertUpdate(DocumentEvent e) { validarBloques(); }
            });

            pack();
            setLocationRelativeTo(parent);
        }
        private void validarBloques(){
            try{
                String texto=txtBloques.getText().trim();
                if(!texto.isEmpty()){
                    int bloquesSolicitados=Integer.parseInt(texto);
                    if(bloquesSolicitados <=0){
                        lblAdvertencia.setText("El tamaño debe ser mayor a 0");
                        lblAdvertencia.setForeground(Color.RED);
                    }else if(bloquesSolicitados > bloquesDisponibles){
                        
                        
                    }else if(bloquesSolicitados==bloquesDisponibles){
                        lblAdvertencia.setText("Se utilizaran TODOS los bloques disponibles");
                        lblAdvertencia.setForeground(Color.ORANGE);
                                
                    }else{
                        lblAdvertencia.setText(" Tamaño válido");
                        lblAdvertencia.setForeground(new Color(0, 128, 0)); // verde
                    }
                }else{
                    lblAdvertencia.setText(" ");
                    lblAdvertencia.setForeground(Color.BLACK);
                }
            }catch (NumberFormatException ex){
                lblAdvertencia.setText("Debe ingresar un numero valido");
                lblAdvertencia.setForeground(Color.RED);
            }
        }
       
        
       
        public boolean fueConfirmado() {
            return confirmado;
        }   
        
        
    }
    
    private void refrescarColaProcesos(){
        Proceso[] procesos = sistema.getColaProcesos().listarProcesos(); 
        
        DefaultListModel<String> modelo = new DefaultListModel<>();
        
        for (int i = 0; i < procesos.length; i++) {
            Proceso p = procesos[i];
            if (p != null) {
                // Mostrar información básica del proceso
                String texto;
                if(p.esDirectorio()){
                    texto = p.getId() + " | " + p.getOperacion() + " | [DIR] " +
                            p.getNombreDirectorio();
                }else if(p.getArchivo()!=null ){
                    texto = p.getId() + " | " 
                    + p.getOperacion() + " | " 
                    + p.getArchivo().getNombre();
                }else{
                    texto = p.getId() + " | " 
                    + p.getOperacion() + " | (sin nombre)";
                }
                
                modelo.addElement(texto);
            }
        }
        processList.setModel(modelo);
        processScrollPane.setViewportView(processList);
        
         
    }
    
    private void configurarTreeRenderer() {
        fileSystemTree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value, 
                    boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {

                super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                Object userObject = node.getUserObject();

                if (userObject instanceof Directorio) {
                    // Es un directorio
                    Directorio dir = (Directorio) userObject;
                    setText(dir.getNombre());
                    setIcon(UIManager.getIcon("FileView.directoryIcon"));
                } else if (userObject instanceof Archivo) {
                    // Es un archivo
                    Archivo arch = (Archivo) userObject;
                    setText(arch.getNombre());
                    setIcon(UIManager.getIcon("FileView.fileIcon"));
                } else if (userObject instanceof String) {
                    // Para el nodo raíz u otros casos
                    setText(userObject.toString());
                    setIcon(UIManager.getIcon("FileView.directoryIcon"));
                }

                return this;
            }
        });
    }
    
    private DefaultMutableTreeNode crearNodoDirectorio(Directorio dir) {
        DefaultMutableTreeNode nodo = new DefaultMutableTreeNode(dir); // userObject = Directorio
      
        for (Directorio sub: dir.listarSubdirectorios()) {
            nodo.add(crearNodoDirectorio(sub));
            
            
        }
        
        for(Archivo archivo: dir.listarArchivos()){
            DefaultMutableTreeNode archivoNode = new DefaultMutableTreeNode(archivo);
            nodo.add(new DefaultMutableTreeNode(archivo));
        }
        return nodo;
        
         
    }
    
    private void refrescarArbol() {
         Directorio raiz = sistema.getRaiz();
        DefaultMutableTreeNode rootNode = crearNodoDirectorio(raiz);
        DefaultTreeModel model =  new DefaultTreeModel(rootNode);
    
        configurarTreeRenderer(); // Asegúrate de llamar esto
        fileSystemTree.setModel(model);
    }
    
    
    public class CrearDirectorioDialog extends JDialog{
        public String nombre;
        public String rutaPadre;
        private boolean confirmado=false;
        
        public CrearDirectorioDialog(JFrame parent, String [] rutasDisponibles){
            super(parent, "Crear directorio ", true);
            setLayout(new GridLayout(3,2));
            
            add(new JLabel("Nombre del directorio:"));
            JTextField txtNombre = new JTextField();
            add(txtNombre);

            add(new JLabel("Directorio padre:"));
            
            //Verificar y asegurar que hhay rutas 
            if (rutasDisponibles == null || rutasDisponibles.length == 0) {
                rutasDisponibles = new String[]{"root"};
                System.out.println("DEBUG - Diálogo: No hay rutas disponibles, usando 'root' por defecto");
            }
            JComboBox<String> combo = new JComboBox<>(rutasDisponibles);
            // DEBUG: Mostrar las rutas disponibles
            System.out.println("DEBUG - Diálogo - Rutas disponibles:");
                for (String ruta : rutasDisponibles) {
                    System.out.println("  - '" + ruta + "'");
                }
            add(combo);
            
           JButton btnAceptar = new JButton("Aceptar");
            btnAceptar.addActionListener(e -> {
                nombre = txtNombre.getText().trim();
                rutaPadre = (String) combo.getSelectedItem();
                //debUG DETALLADO
                System.out.println("DEBUG - Diálogo - Botón Aceptar:");
                System.out.println("  Nombre: '" + nombre + "'");
                System.out.println("  Ruta padre seleccionada: '" + rutaPadre + "'");
                System.out.println("  Combo box tiene " + combo.getItemCount() + " elementos");
                
                // VALIDACIÓN CRÍTICA: Si rutaPadre es null, usar "root"
                if (rutaPadre == null || rutaPadre.trim().isEmpty()) {
                    rutaPadre = "root";
                    System.out.println("DEBUG - Diálogo - Ruta padre era null, usando 'root'");
                }
                
                // Validar que el nombre no esté vacío
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El nombre no puede estar vacío");
                    return;
                }

                
                
                confirmado = true;
                dispose();
            });
            add(btnAceptar);
            
             JButton btnCancelar = new JButton("Cancelar");
            btnCancelar.addActionListener(e -> {
                System.out.println("DEBUG - Diálogo - Cancelado por usuario");
                dispose(); 
            });
            add(btnCancelar);

            pack();
            setLocationRelativeTo(parent);
            
            // DEBUG inicial
            System.out.println("DEBUG - Diálogo - Inicializado con " + rutasDisponibles.length + " rutas");
            
            
        }
        public boolean fueConfirmado() {
            return confirmado;
        }   
    }
    
    private void actualizarVisualizacionBloques(){
        // Limpiar el panel
        StoragePanel.removeAll();

        Disco disco = sistema.getDisco();
        int totalBloques = disco.getTotalBloques();
        for (int i = 0; i < totalBloques; i++) {
            JLabel bloqueLabel = new JLabel("" + i, SwingConstants.CENTER);
            bloqueLabel.setOpaque(true);
            bloqueLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            bloqueLabel.setFont(new Font("Arial", Font.BOLD, 10));
            
            String nombreArchivo = disco.getArchivoEnBloque(i);
            if(nombreArchivo != null){
                Archivo archivo = sistema.buscarArchivoPorNombre(nombreArchivo);
                if(archivo != null){
                    bloqueLabel.setBackground(archivo.getColor());
                    bloqueLabel.setForeground(Color.WHITE);
                    bloqueLabel.setToolTipText("Bloque " + i + " - " + archivo.getNombre());

                }else{
                    bloqueLabel.setBackground(Color.GRAY);
                    bloqueLabel.setForeground(Color.WHITE);
                    bloqueLabel.setToolTipText("Bloque " + i + " - " + nombreArchivo);

                }
            }else{
                // Bloque libre
                bloqueLabel.setBackground(Color.LIGHT_GRAY);
                bloqueLabel.setForeground(Color.BLACK);
                bloqueLabel.setToolTipText("Bloque " + i + " - Libre");
                
            }
            StoragePanel.add(bloqueLabel);
        }
        StoragePanel.revalidate();
        StoragePanel.repaint();
        actualizarContadoresBloques();

 
    }
    
    public void actualizarUIPorRol(Usuario.Rol rol){
        boolean esAdmin =(rol == Usuario.Rol.ADMIN);
        lblModo.setText("Modo actual: " + (esAdmin ? "Administrador" : "Usuario"));
        lblModo.setForeground(esAdmin ? java.awt.Color.RED : java.awt.Color.BLUE);
        cambioInterno = true;
        chkAdmin.setSelected(esAdmin);
        cambioInterno = false;
        
        btnEliminarArchivo.setEnabled(esAdmin);
        btnRenombrar.setEnabled(esAdmin);
        btnCrearDirectorio.setEnabled(esAdmin);
        btnEjecutar.setEnabled(esAdmin);
        btnCrearArchivo.setEnabled(esAdmin);
        btnGuardarEstado.setEnabled(esAdmin);
        
        
        
        
        
    
    }
    
    private void refrescarTablaAsignacion() {
        // Primero, asegurémonos de que la tabla tenga el modelo correcto
        if (assignmentTab.getModel() == null) {
            String[] columnNames = {"Nombre Archivo", "Bloques Asignados", "Espacio"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);
            assignmentTab.setModel(model);
        }

        DefaultTableModel model = (DefaultTableModel) assignmentTab.getModel();
        model.setRowCount(0); // Limpiar tabla

        // Obtener todos los archivos como arreglo
        Archivo[] todosArchivos = sistema.obtenerTodosLosArchivos();
        
        
        for (int i = 0; i < todosArchivos.length; i++) {
            Archivo archivo = todosArchivos[i];
            String cadenaBloques = sistema.getDisco().obtenerCadenaBloques(archivo.getPrimerBloque());
            String espacio = archivo.getTamanioEnBloques() + " bloques";

            model.addRow(new Object[]{
                archivo.getNombre(),
                cadenaBloques,
                espacio
            });
        }

        // Colorear las filas de la tabla - VERSIÓN CORREGIDA
        if (todosArchivos.length > 0) {
            // Crear el renderer como una variable separada
            DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, 
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                    // Usar el arreglo de archivos
                    Archivo[] archivosArray = sistema.obtenerTodosLosArchivos();
                    if (row < archivosArray.length) {
                        Archivo archivo = archivosArray[row];
                        c.setBackground(archivo.getColor());
                        c.setForeground(Color.WHITE);
                    }

                    return c;
                }
            };

            // Aplicar el renderer a todas las columnas
            for (int i = 0; i < assignmentTab.getColumnCount(); i++) {
                assignmentTab.getColumnModel().getColumn(i).setCellRenderer(renderer);
            }
        }
    }
    
    private void actualizarContadoresBloques() {
        Disco disco = sistema.getDisco();
        int total = disco.getTotalBloques();
        int ocupados = disco.getBloquesOcupados();
        int libres = disco.getBloquesLibres();
        double porcentajeOcupado = (ocupados * 100.0) / total;

        // Actualizar los labels
        totalBlocksLabel.setText("Bloques totales: " + total);
        usedBlocksLabel.setText(" | Bloques usados: " + ocupados + " (" + String.format("%.1f", porcentajeOcupado) + "%)");
        availableBlocksLabel.setText(" | Bloques disponibles: " + libres);
    }
    


        
    


    
    
            
        

    
    
   
    
    


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainSplitPane = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        fileSystemTree = new javax.swing.JTree();
        rightSplitPane = new javax.swing.JSplitPane();
        tablePanel = new javax.swing.JPanel();
        assignmentTable = new javax.swing.JScrollPane();
        assignmentTab = new javax.swing.JTable();
        StoragePanel = new javax.swing.JPanel();
        upperRightSplit = new javax.swing.JSplitPane();
        processPanel = new javax.swing.JPanel();
        processScrollPane = new javax.swing.JScrollPane();
        processList = new javax.swing.JList<>();
        statsPanel = new javax.swing.JPanel();
        totalBlocksLabel = new javax.swing.JLabel();
        usedBlocksLabel = new javax.swing.JLabel();
        availableBlocksLabel = new javax.swing.JLabel();
        buttomsPanel = new javax.swing.JPanel();
        btnGuardarEstado = new javax.swing.JButton();
        btnCrearArchivo = new javax.swing.JButton();
        btnCrearDirectorio = new javax.swing.JButton();
        btnEliminarArchivo = new javax.swing.JButton();
        btnEjecutar = new javax.swing.JButton();
        btnRenombrar = new javax.swing.JButton();
        chkAdmin = new javax.swing.JCheckBox();
        lblModo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(1200, 800));

        mainSplitPane.setDividerLocation(300);

        fileSystemTree.setBackground(new java.awt.Color(255, 255, 255));
        fileSystemTree.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        fileSystemTree.setForeground(new java.awt.Color(0, 0, 0));
        jScrollPane1.setViewportView(fileSystemTree);

        mainSplitPane.setLeftComponent(jScrollPane1);

        rightSplitPane.setDividerLocation(300);
        rightSplitPane.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);

        tablePanel.setLayout(new java.awt.BorderLayout());

        assignmentTable.setBorder(javax.swing.BorderFactory.createTitledBorder("Tabla de asignacion de archivos"));

        assignmentTab.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nombre Archivo", "Primer Bloque", "Bloques Asignados"
            }
        ));
        assignmentTab.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        assignmentTab.setFillsViewportHeight(true);
        assignmentTable.setViewportView(assignmentTab);

        tablePanel.add(assignmentTable, java.awt.BorderLayout.LINE_START);
        assignmentTable.getAccessibleContext().setAccessibleName("");

        StoragePanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Almacenamiento"));
        StoragePanel.setLayout(new java.awt.GridLayout(8, 8));
        tablePanel.add(StoragePanel, java.awt.BorderLayout.PAGE_END);

        rightSplitPane.setTopComponent(tablePanel);

        upperRightSplit.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);

        processScrollPane.setViewportBorder(javax.swing.BorderFactory.createTitledBorder("Cola de Procesos"));

        processList.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        processScrollPane.setViewportView(processList);

        processPanel.add(processScrollPane);

        upperRightSplit.setLeftComponent(processPanel);

        totalBlocksLabel.setText("Bloques totales: 64");
        statsPanel.add(totalBlocksLabel);

        usedBlocksLabel.setText("Bloques usados: 0");
        statsPanel.add(usedBlocksLabel);

        availableBlocksLabel.setText("Bloques disponibles> 64");
        statsPanel.add(availableBlocksLabel);

        upperRightSplit.setRightComponent(statsPanel);

        rightSplitPane.setRightComponent(upperRightSplit);

        mainSplitPane.setRightComponent(rightSplitPane);

        getContentPane().add(mainSplitPane, java.awt.BorderLayout.CENTER);

        btnGuardarEstado.setText("Guardar Estado");
        btnGuardarEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarEstadoActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnGuardarEstado);

        btnCrearArchivo.setText("Crear Archivo");
        btnCrearArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearArchivoActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnCrearArchivo);

        btnCrearDirectorio.setText("Crear directorio");
        btnCrearDirectorio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearDirectorioActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnCrearDirectorio);

        btnEliminarArchivo.setText("Eliminar");
        btnEliminarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarArchivoActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnEliminarArchivo);

        btnEjecutar.setText("Ejecutar siguiente");
        btnEjecutar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEjecutarActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnEjecutar);

        btnRenombrar.setText("Renombrar");
        btnRenombrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRenombrarActionPerformed(evt);
            }
        });
        buttomsPanel.add(btnRenombrar);

        chkAdmin.setText("Modo Administrador");
        chkAdmin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkAdminActionPerformed(evt);
            }
        });
        buttomsPanel.add(chkAdmin);

        lblModo.setText("Modo actual: Usuario");
        buttomsPanel.add(lblModo);

        getContentPane().add(buttomsPanel, java.awt.BorderLayout.NORTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents
    


   


    
    
    private void btnEjecutarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEjecutarActionPerformed
        
        try{
            Proceso siguiente = sistema.getColaProcesos().obtenerSiguiente();
    
        if(siguiente != null){
            // DEBUG: Mostrar información del proceso
            System.out.println("=== EJECUTANDO ESTE PROCESO ===");
            System.out.println("DEBUG - Proceso: " + siguiente.getId()+ 
                              ", Operación: " + siguiente.getOperacion() + 
                              ", Es directorio: " + siguiente.esDirectorio() + 
                              ", Ruta destino: " + siguiente.getRutaDestino());
            if(sistema.getUsuarioActual().getRol() == Usuario.Rol.USUARIO){
                String carpetaUsuario = "root/" + sistema.getUsuarioActual().getNombre();
                if(!siguiente.getRutaDestino().startsWith(carpetaUsuario)){
                    JOptionPane.showMessageDialog(this,
                        "No tienes permisos para ejecutar procesos sobre '" + siguiente.getRutaDestino() + "'.\n" +
                        "Solo puedes ejecutar procesos dentro de tu carpeta: " + carpetaUsuario,
                        "Permiso denegado",
                        JOptionPane.WARNING_MESSAGE);
                    return; // detener ejecución
                }
            }
            if(siguiente.getOperacion() == Proceso.TipoOperacion.CREAR){
                Directorio destino = sistema.buscarDirectorioPorRuta(siguiente.getRutaDestino());

                // DEBUG
                System.out.println("DEBUG - Directorio destino: " + (destino != null ? destino.getNombre() : "NO ENCONTRADO"));

                if(destino != null){
                    // PRIMERO verificar si es un directorio (esto tiene prioridad)
                    if(siguiente.esDirectorio()){
                        System.out.println("DEBUG - Creando DIRECTORIO: " + siguiente.getNombreDirectorio());
                        Directorio nuevo = new Directorio(
                            siguiente.getNombreDirectorio(),
                            destino, 
                            sistema.getMax_subdirectorios(), 
                            sistema.getMax_Archivos()
                        );
                        boolean agregado = destino.agregarDirectorio(nuevo);
                        if(agregado){
                            System.out.println("DEBUG -  Directorio " + siguiente.getNombreDirectorio() + "' creado en '" + destino.getNombre() + "'" );
                        }else{
                            System.out.println("DEBUG -  ERROR: No se pudo agregar el directorio");
                        }

                    } 
                    
                    else if(siguiente.getArchivo() != null){
                        //Crear archivo
                        Archivo archivo = siguiente.getArchivo();
                        System.out.println("DEBUG - Creando ARCHIVO: " + archivo.getNombre());

                        // Verificar si el archivo es un directorio 
                        if(archivo.esDirectorio()){
                            System.out.println("DEBUG - El archivo es un directorio, creando como directorio");
                            Directorio nuevo = new Directorio(
                                archivo.getNombre(),
                                destino, 
                                sistema.getMax_subdirectorios(), 
                                sistema.getMax_Archivos()
                            );
                            destino.agregarDirectorio(nuevo);
                        } else {
                            // Es un archivo normal
                            System.out.println("DEBUG - Intentando asignar bloques para archivo");
                            int primerBloque = sistema.getDisco().asignarBloquesEncadenados(
                            archivo.getTamanioEnBloques(), archivo.getNombre());
                            
                            if(primerBloque == -1){
                               System.out.println(" ERROR: No hay suficientes bloques disponibles. El archivo '" 
                                + archivo.getNombre() + "' NO se crea."); 
                               JOptionPane.showMessageDialog(this,
                                    "No hay suficientes bloques disponibles para crear el archivo '" + archivo.getNombre() + "'.",
                                    "Error de espacio",
                                    JOptionPane.WARNING_MESSAGE);
                            }else{
                                archivo.setPrimerBloque(primerBloque);
                                destino.agregarArchivo(archivo);
                                System.out.println(" Archivo creado exitosamente, primer bloque: " + primerBloque);
                            }
                            
                        }
                    } else {
                        System.out.println("DEBUG - ERROR: Proceso de creación sin archivo ni directorio definido");
                    }
                } else {
                    System.out.println("DEBUG - ERROR: No se pudo encontrar el directorio destino: " + siguiente.getRutaDestino());
                }
            }

            // DEBUG: Verificar estructura actual
            System.out.println("DEBUG - Estructura actual del sistema:");
//            imprimirEstructura(sistema.getDirectorioRaiz(), 0);

            refrescarArbol();
            refrescarTablaAsignacion();
            actualizarVisualizacionBloques();
            refrescarColaProcesos();

            } else {
                JOptionPane.showMessageDialog(this, "No hay procesos pendientes.");
            }
        }catch(Exception e){
            System.out.println("ERROR CRÍTICO: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al ejecutar: " + e.getMessage());
        }
        
        
            
    }//GEN-LAST:event_btnEjecutarActionPerformed

    private void btnCrearDirectorioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearDirectorioActionPerformed
        String[] rutas = sistema.listarRutasDirectorios();
        
        // DEBUG: Verificar las rutas antes de pasar al diálogo
        System.out.println("DEBUG - btnCrearDirectorio - Rutas obtenidas del sistema:");
        if(rutas==null){
            System.out.println("  - rutas es NULL");
            rutas = new String[]{"root"};
        }else if(rutas.length == 0){
            System.out.println("  - rutas está VACÍO");
            rutas = new String[]{"root"};
        }else{
            for (String ruta : rutas) {
                System.out.println("  - '" + ruta + "'");
            }
        }
        
        CrearDirectorioDialog dialog = new CrearDirectorioDialog(this, rutas);
        dialog.setVisible(true);
        
        if(dialog.fueConfirmado()){
            
            String rutaDestino = dialog.rutaPadre;
            if(rutaDestino==null || rutaDestino.trim().isEmpty()) {
               rutaDestino = "root";
               System.out.println("DEBUG - Ruta destino era null, usando 'root' por defecto");
               String carpetaUsuario = "root/" + sistema.getUsuarioActual().getNombre();
               if(!rutaDestino.startsWith(carpetaUsuario)){
                   JOptionPane.showMessageDialog(this,
                    "No tienes permisos para crear directorios en '" + rutaDestino + "'.\n" +
                    "Solo puedes crear dentro de tu carpeta: " + carpetaUsuario,
                    "Permiso denegado",
                    JOptionPane.WARNING_MESSAGE);
                    return; 
               }
            }
            if(sistema.getUsuarioActual().getRol() == Usuario.Rol.USUARIO){
                
            }
            System.out.println("DEBUG - btnCrearDirectorio - Creando proceso:");
            System.out.println("  Nombre directorio: '" + dialog.nombre + "'");
            System.out.println("  Ruta destino: '" + rutaDestino + "'");
            
            Proceso p = new Proceso(
            "P" + sistema.getContadorProcesos(),
            Proceso.TipoOperacion.CREAR,
            rutaDestino, sistema.getUsuarioActual().getNombre(), null  // ← Usar la ruta corregida
            );
        p.setNombreDirectorio(dialog.nombre);
        p.setEsDirectorio(true);
        sistema.getColaProcesos().agregarProceso(p);
        refrescarColaProcesos();
        
        // DEBUG: Verificar el proceso recién creado
        System.out.println("DEBUG - Proceso creado:");
        System.out.println("  Ruta destino en proceso: '" + p.getRutaDestino() + "'");
        }else{
            System.out.println("DEBUG btnCrearDirectorio - Diálogo cancelado");
        }
    }//GEN-LAST:event_btnCrearDirectorioActionPerformed

    private void btnEliminarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarArchivoActionPerformed
     //obtiene la seleccion actual der arbol
        TreePath  selectedPath=fileSystemTree.getAnchorSelectionPath();
        if(selectedPath==null){
            JOptionPane.showMessageDialog(this, "Seleccione un archivo o directorio para eliminar. ",  "Seleccion requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
       DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) selectedPath.getLastPathComponent();
       Object userObject = selectedNode.getUserObject();
       String nombreElemento;
       if( userObject instanceof Directorio){
           nombreElemento = ((Directorio) userObject).getNombre();
       }else if(userObject instanceof Archivo){
           nombreElemento = ((Archivo) userObject).getNombre();
       }else{
           nombreElemento = userObject.toString();
       }
       
       String rutaCompleta = obtenerRutaCompleta(selectedNode);
       String tipoElemento = sistema.obtenerTipoElemento(rutaCompleta);
      
       System.out.println("DEBUG - Intentando eliminar: " + rutaCompleta);
       System.out.println("DEBUG - Tipo: " + tipoElemento);
       
       //verifica si es la raiz
       
       if(rutaCompleta.equals("root")){
           JOptionPane.showMessageDialog(this, "No se puede eliminar el directorio raiz.", "Operacion no permitida", JOptionPane.ERROR_MESSAGE);
           return;
       }
       
       if(sistema.getUsuarioActual().getRol() == Usuario.Rol.USUARIO){
           String carpetaUsuario = "root/" + sistema.getUsuarioActual().getNombre();
           
           if(!rutaCompleta.startsWith(carpetaUsuario)){
               JOptionPane.showMessageDialog(this,
                "No tienes permisos para eliminar '" + rutaCompleta + "'.\n" +
                "Solo puedes eliminar elementos dentro de tu carpeta: " + carpetaUsuario,
                "Permiso denegado",
                JOptionPane.WARNING_MESSAGE);
               return;
           }
       }
       
       String mensaje;
       if(tipoElemento.equals("directorio")){
           mensaje="¿Está seguro de que desea eliminar el directorio '" + nombreElemento + "'?\n\n" +  "¡ADVERTENCIA: Se eliminarán TODOS los archivos y subdirectorios contenidos!";
       }else{
           mensaje= "¿Está seguro de que desea eliminar el archivo '" + nombreElemento + "'?";
       }
       
       int confirmacion= JOptionPane.showConfirmDialog(this, mensaje, "Confirmar eliminación", JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE );
       
       if(confirmacion==JOptionPane.YES_OPTION){
           boolean eliminado = sistema.elimnarElemento(rutaCompleta);
           if(eliminado){
               JOptionPane.showMessageDialog(this, tipoElemento.equals("directorio")? "Directorio eliminado correctamente." : "Archivo eliminado correctamente.", "Eliminacion exitosa", JOptionPane.INFORMATION_MESSAGE);
               refrescarArbol();
               refrescarTablaAsignacion();
               actualizarVisualizacionBloques();
               refrescarColaProcesos();
               
           }else{
               JOptionPane.showMessageDialog(this, "No se pudo eliminar el elemento.", "Error", JOptionPane.ERROR_MESSAGE);
           }
       }
    }//GEN-LAST:event_btnEliminarArchivoActionPerformed

    private void btnCrearArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearArchivoActionPerformed
        String[] rutas = sistema.listarRutasDirectorios(); 
        int bloquesDisponibles=sistema.getDisco().getBloquesLibres();
         
        
       
        //verifica si hay espacio disponible
        if(bloquesDisponibles<=0){
            JOptionPane.showMessageDialog(this, "No hay bloques disponibles\n El disco esta lleno (36/36) bloques utilizados.", "Disco lleno", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        
        
        CrearArchivoDialog dialog = new CrearArchivoDialog(this, rutas, sistema.getDisco().contarLibres());
        dialog.setVisible(true);

        // Si el usuario confirmó
        if(dialog.fueConfirmado()){
            if(sistema.getUsuarioActual().getRol() == Usuario.Rol.USUARIO){
                String carpetaUsuario="root/" + sistema.getUsuarioActual().getNombre();
                if(!dialog.directorio.startsWith(carpetaUsuario)){
                    JOptionPane.showMessageDialog(this,
                    "No tienes permisos para crear archivos en '" + dialog.directorio + "'.\n" +
                    "Solo puedes crear dentro de tu carpeta: " + carpetaUsuario,
                    "Permiso denegado",
                    JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            if(dialog.bloques > sistema.getDisco().contarLibres()){
                JOptionPane.showMessageDialog(this,
            "No hay suficientes bloques disponibles.\n" +
            "Solicitados: " + dialog.bloques + 
            ", Disponibles: " + sistema.getDisco().contarLibres(),
            "Error de espacio",
            JOptionPane.WARNING_MESSAGE);
            }
            Archivo archivo=new Archivo(
            dialog.nombre,dialog.bloques, sistema.getUsuarioActual().getNombre(),false
            );
            
            Directorio destino= sistema.buscarDirectorioPorRuta(dialog.directorio);
            if(destino!=null){
              
                Proceso p = new Proceso(
                "P" + sistema.getContadorProcesos(), Proceso.TipoOperacion.CREAR, dialog.directorio, sistema.getUsuarioActual().getNombre(), archivo
                );
                sistema.getColaProcesos().agregarProceso(p);
                
                refrescarArbol();
                refrescarColaProcesos();
            }else{
                JOptionPane.showMessageDialog(this, "Ruta inválida, no se encontró el directorio destino.");
            }    
        }    
    }//GEN-LAST:event_btnCrearArchivoActionPerformed

    private void btnRenombrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenombrarActionPerformed
        TreePath selectedPath = fileSystemTree.getSelectionPath();
        
        if (selectedPath == null) {
        JOptionPane.showMessageDialog(this, 
            "Seleccione un archivo o directorio para renombrar.", 
            "Selección requerida", 
            JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) selectedPath.getLastPathComponent();
        Object userObject = selectedNode.getUserObject();
        
        String nombreActual;
        if(userObject instanceof Directorio){
            nombreActual = ((Directorio) userObject).getNombre();
        }else if( userObject instanceof Archivo){
            nombreActual = ((Archivo) userObject).getNombre();
        }else{
            nombreActual = userObject.toString();
        }
        
        if(nombreActual.equals("root")){
            JOptionPane.showMessageDialog(this,"No se puede renombrar el directorio raíz.", 
            "Operación no permitida", 
            JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String rutaCompleta = obtenerRutaCompleta(selectedNode);
        
        if( sistema.getUsuarioActual().getRol() == Usuario.Rol.USUARIO){
            JOptionPane.showMessageDialog(this,
            "No tienes permisos para renombrar elementos.\n" +
            "Esta operación solo está permitida para administradores.",
            "Permiso denegado",
            JOptionPane.WARNING_MESSAGE);
            return; // detener aquí
        }
        String nuevoNombre = JOptionPane.showInputDialog(this, 
        "Nuevo nombre para '" + nombreActual + "':", 
        "Renombrar", 
        JOptionPane.QUESTION_MESSAGE);
        
        if(nuevoNombre==null){
            return;
        }
        
        if(nuevoNombre.isEmpty()){
            JOptionPane.showMessageDialog(this, 
            "El nombre no puede estar vacío.", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if(nuevoNombre.equals(nombreActual)){
            JOptionPane.showMessageDialog(this, 
            "El nuevo nombre es igual al nombre actual.", 
            "Sin cambios", 
            JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if(nuevoNombre.contains("/") ||nuevoNombre.contains("\\") || nuevoNombre.contains(":") ){
            JOptionPane.showMessageDialog(this, 
            "El nombre no puede contener los caracteres: / \\ :", 
            "Nombre inválido", 
            JOptionPane.ERROR_MESSAGE);
            return;
        }
        System.out.println("DEBUG - Intentando renombrar: " + rutaCompleta + " -> " + nuevoNombre);
        
        boolean renombrado = sistema.renombrarElemntos(rutaCompleta, nuevoNombre);
        
        if(renombrado){
            JOptionPane.showMessageDialog(this, 
            "Elemento renombrado correctamente: '" + nombreActual + "' -> '" + nuevoNombre + "'", 
            "Renombrado exitoso", 
            JOptionPane.INFORMATION_MESSAGE);
            
            refrescarArbol();
            refrescarTablaAsignacion();
            actualizarVisualizacionBloques();
            
            System.out.println("DEBUG - Renombrado completado exitosamente");
            
            
        }else{
             JOptionPane.showMessageDialog(this, 
            "No se pudo renombrar el elemento. Puede que ya exista otro elemento con ese nombre.", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
            System.out.println("DEBUG - Error en el renombrado");
        }     
    }//GEN-LAST:event_btnRenombrarActionPerformed

    private void chkAdminActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAdminActionPerformed
        boolean esAdmin=chkAdmin.isSelected();
        if(esAdmin){
            sistema.setUsuarioActual(new Usuario("admin",Usuario.Rol.ADMIN));
            actualizarUIPorRol(Usuario.Rol.ADMIN);
        }else{
            sistema.setUsuarioActual(new Usuario("usuario", Usuario.Rol.USUARIO));
            actualizarUIPorRol(Usuario.Rol.USUARIO);
        }
    }//GEN-LAST:event_chkAdminActionPerformed

    private void btnGuardarEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarEstadoActionPerformed
         JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccione dónde guardar el estado del sistema");
        fileChooser.setSelectedFile(new File("estado.txt")); // nombre sugerido

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            sistema.guardarEstadoEnTexto(archivo.getAbsolutePath());
            JOptionPane.showMessageDialog(this,
                "Estado guardado en: " + archivo.getAbsolutePath(),
                "Guardado exitoso",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarEstadoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(mainGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(mainGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(mainGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(mainGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new mainGUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel StoragePanel;
    private javax.swing.JTable assignmentTab;
    private javax.swing.JScrollPane assignmentTable;
    private javax.swing.JLabel availableBlocksLabel;
    private javax.swing.JButton btnCrearArchivo;
    private javax.swing.JButton btnCrearDirectorio;
    private javax.swing.JButton btnEjecutar;
    private javax.swing.JButton btnEliminarArchivo;
    private javax.swing.JButton btnGuardarEstado;
    private javax.swing.JButton btnRenombrar;
    private javax.swing.JPanel buttomsPanel;
    private javax.swing.JCheckBox chkAdmin;
    private javax.swing.JTree fileSystemTree;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblModo;
    private javax.swing.JSplitPane mainSplitPane;
    private javax.swing.JList<String> processList;
    private javax.swing.JPanel processPanel;
    private javax.swing.JScrollPane processScrollPane;
    private javax.swing.JSplitPane rightSplitPane;
    private javax.swing.JPanel statsPanel;
    private javax.swing.JPanel tablePanel;
    private javax.swing.JLabel totalBlocksLabel;
    private javax.swing.JSplitPane upperRightSplit;
    private javax.swing.JLabel usedBlocksLabel;
    // End of variables declaration//GEN-END:variables
}

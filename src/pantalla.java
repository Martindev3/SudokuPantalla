import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import negocio.InstanciaSudoku;
import negocio.Sudoku;

public class pantalla extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTextField[][] celdas;
    private Sudoku sudoku;
    private boolean[][] celdasInmutables;
    private JPanel panelTablero;
    private JLabel labelEstado;
    
    public pantalla() {
        inicializarVentana();
        inicializarTablero();
        crearBotones();
    }
    
    private void inicializarVentana() {
        setTitle("Sudoku - Juego Visual");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        
        // Configurar tamaño de la ventana
        setSize(600, 700);
        setLocationRelativeTo(null);
    }
    
    private void inicializarTablero() {
       
        int[][] tableroInicial = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };
        
        InstanciaSudoku instancia = new InstanciaSudoku(tableroInicial);
        sudoku = new Sudoku(instancia);
        
        celdas = new JTextField[9][9];
        celdasInmutables = new boolean[9][9];
        
        panelTablero = new JPanel(new GridLayout(9, 9, 1, 1));
        panelTablero.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
        panelTablero.setBackground(Color.BLACK);
        
        // Determinar qué celdas son inmutables
        for (int fila = 0; fila < 9; fila++) {
            for (int col = 0; col < 9; col++) {
                celdasInmutables[fila][col] = !sudoku.celdaModificable(fila, col);
            }
        }
        
        // Crear las celdas del tablero
        for (int fila = 0; fila < 9; fila++) {
            for (int col = 0; col < 9; col++) {
                JTextField celda = new JTextField();
                celda.setHorizontalAlignment(JTextField.CENTER);
                celda.setFont(new Font("Arial", Font.BOLD, 24));
                
                // Configurar colores según el cuadrante y si es inmutable
                int valor = obtenerValorCelda(fila, col);
                if (valor != 0) {
                    celda.setText(String.valueOf(valor));
                }
                
                // Colores alternados para los cuadrantes
                Color colorFondo;
                if (celdasInmutables[fila][col]) {
                    colorFondo = new Color(220, 220, 220); // Gris claro para inmutables
                } else {
                    colorFondo = Color.WHITE; // Blanco para modificables
                }
                
                // Alternar colores de fondo para cuadrantes.
                int cuadranteFila = fila / 3;
                int cuadranteCol = col / 3;
                if ((cuadranteFila + cuadranteCol) % 2 == 0) {
                    if (celdasInmutables[fila][col]) {
                        colorFondo = new Color(200, 200, 200);
                    } else {
                        colorFondo = new Color(245, 245, 245);
                    }
                }
                
                celda.setBackground(colorFondo);
                celda.setForeground(celdasInmutables[fila][col] ? Color.BLACK : new Color(0, 100, 200));
                
                // Hacer las celdas inmutables no editables
                celda.setEditable(!celdasInmutables[fila][col]);
                
                // Bordes más gruesos para separar cuadrantes
                Border border;
                int top = (fila % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = 1;
                int right = 1;
                border = BorderFactory.createMatteBorder(top, left, bottom, right, Color.BLACK);
                celda.setBorder(border);
                
                // Agregar listener para validar entrada
                final int f = fila;
                final int c = col;
                celda.addKeyListener(new KeyAdapter() {
                    @Override
                    public void keyTyped(KeyEvent e) {
                        char caracter = e.getKeyChar();
                        if (!Character.isDigit(caracter) || caracter == '0') {
                            e.consume(); // No permitir caracteres no numéricos o cero
                        }
                    }
                    
                    @Override
                    public void keyReleased(KeyEvent e) {
                        validarYActualizarCelda(f, c);
                    }
                });
                
                celdas[fila][col] = celda;
                panelTablero.add(celda);
            }
        }
        
        add(panelTablero, BorderLayout.CENTER);
    }
    
    private int obtenerValorCelda(int fila, int col) {
        // Probar valores del 1 al 9 para encontrar el correcto
        // Esto funciona porque valorCorrectoEnCelda verifica si el valor en esa posición es igual
        for (int valor = 1; valor <= 9; valor++) {
            if (sudoku.valorCorrectoEnCelda(fila, col, valor)) {
                return valor;
            }
        }
        return 0; // Celda vacía
    }
    
    private void validarYActualizarCelda(int fila, int col) {
        if (celdasInmutables[fila][col]) {
            return; // No validar celdas inmutables
        }
        
        JTextField celda = celdas[fila][col];
        String texto = celda.getText().trim();
        
        if (texto.isEmpty()) {
            // Celda vacía - restaurar color normal
            celda.setForeground(new Color(0, 100, 200));
            actualizarEstado("Celda vacía");
            return;
        }
        
        try {
            int valor = Integer.parseInt(texto);
            if (valor >= 1 && valor <= 9) {
                try {
                    // Intentar modificar la celda
                    if (sudoku.celdaModificable(fila, col)) {
                        sudoku.modificarCelda(fila, col, valor);
                        celda.setForeground(new Color(0, 150, 0)); // Verde para valores válidos
                        actualizarEstado("Valor ingresado correctamente");
                        
                  
                        if (sudoku.tableroCompleto()) {
                            if (sudoku.haySolucion()) {
                                actualizarEstado("¡Felicitaciones! Has completado el Sudoku!");
                                JOptionPane.showMessageDialog(this, 
                                    "¡Felicitaciones!\nHas completado el Sudoku correctamente!", 
                                    "Victoria", 
                                    JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } else {
                        // La celda ya tiene un valor - no se puede modificar según las reglas del juego
                        // Pero permitimos visualmente que el usuario vea el valor
                        celda.setForeground(new Color(0, 100, 200));
                        actualizarEstado("Esta celda ya tiene un valor. Borra el contenido primero.");
                    }
                } catch (Exception e) {
                    celda.setForeground(Color.RED); // Rojo para valores inválidos
                    String mensajeError = e.getMessage();
                    if (mensajeError != null && mensajeError.length() > 60) {
                        mensajeError = mensajeError.substring(0, 60) + "...";
                    }
                    actualizarEstado("Error: " + mensajeError);
                    // Revertir el valor después de un breve delay
                    Timer timer = new Timer(1000, e2 -> {
                        celda.setText("");
                        celda.setForeground(new Color(0, 100, 200));
                        actualizarEstado("Valor revertido");
                    });
                    timer.setRepeats(false);
                    timer.start();
                }
            }
        } catch (NumberFormatException e) {
            // No es un número válido - ya está bloqueado por el KeyListener
        }
    }
    
    private void crearBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout());
        
        JButton btnNuevo = new JButton("Nuevo Juego");
        btnNuevo.addActionListener(e -> nuevoJuego());
        
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> limpiarTablero());
        
        JButton btnVerificar = new JButton("Verificar");
        btnVerificar.addActionListener(e -> verificarTablero());
        
        panelBotones.add(btnNuevo);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnVerificar);
        
        labelEstado = new JLabel("Bienvenido al Sudoku!");
        labelEstado.setHorizontalAlignment(SwingConstants.CENTER);
        labelEstado.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(panelBotones, BorderLayout.CENTER);
        panelInferior.add(labelEstado, BorderLayout.SOUTH);
        
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    private void nuevoJuego() {
        int[][] tableroNuevo = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };
        
        InstanciaSudoku instancia = new InstanciaSudoku(tableroNuevo);
        sudoku = new Sudoku(instancia);
        
        actualizarTableroVisual();
        actualizarEstado("Nuevo juego iniciado");
    }
    
    private void limpiarTablero() {
        for (int fila = 0; fila < 9; fila++) {
            for (int col = 0; col < 9; col++) {
                if (!celdasInmutables[fila][col]) {
                    celdas[fila][col].setText("");
                    celdas[fila][col].setForeground(new Color(0, 100, 200));
                }
            }
        }
        actualizarEstado("Tablero limpiado");
    }
    
    private void verificarTablero() {
        if (sudoku.tableroCompleto()) {
            if (sudoku.haySolucion()) {
                actualizarEstado("¡Felicitaciones! Has completado el Sudoku correctamente!");
                JOptionPane.showMessageDialog(this, 
                    "¡Felicitaciones!\nHas completado el Sudoku correctamente!", 
                    "Victoria", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                actualizarEstado("El tablero está completo pero tiene errores");
                JOptionPane.showMessageDialog(this, 
                    "El tablero está completo pero tiene errores.\nRevisa las filas, columnas y cuadrantes.", 
                    "Error", 
                    JOptionPane.WARNING_MESSAGE);
            }
        } else {
            actualizarEstado("El tablero aún no está completo");
        }
    }
    
    private void actualizarTableroVisual() {
        // Determinar qué celdas son inmutables
        for (int fila = 0; fila < 9; fila++) {
            for (int col = 0; col < 9; col++) {
                celdasInmutables[fila][col] = !sudoku.celdaModificable(fila, col);
                
                int valor = obtenerValorCelda(fila, col);
                if (valor != 0) {
                    celdas[fila][col].setText(String.valueOf(valor));
                } else {
                    celdas[fila][col].setText("");
                }
                
                celdas[fila][col].setEditable(!celdasInmutables[fila][col]);
                celdas[fila][col].setForeground(celdasInmutables[fila][col] ? Color.BLACK : new Color(0, 100, 200));
            }
        }
    }
    
    private void actualizarEstado(String mensaje) {
        labelEstado.setText(mensaje);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            pantalla ventana = new pantalla();
            ventana.setVisible(true);
        });
    }
}


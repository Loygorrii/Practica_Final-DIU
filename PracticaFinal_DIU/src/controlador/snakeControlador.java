package controlador;

import javax.swing.JFrame;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import modelo.snakeModelo;
import vista.snakeVista;
import javax.swing.*;

public class snakeControlador extends JFrame {

    private snakeModelo modelo;
    private snakeVista vista;
    private Timer timer;
    private int delayActual = 150;
    private int puntosAnteriores = 0;
    private String nombreJugador = ""; // AQUÍ METO EL PEDIR EL NOMBRE

    public snakeControlador(){
        pedirNombre();

        modelo = new snakeModelo();
        vista = new snakeVista(modelo);

        modelo.addObserver(vista);

        setTitle("Proyecto Final - Snake");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(vista);
        pack();
        setLocationRelativeTo(null);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                snakeModelo.Direccion dirActual = modelo.getDireccionActual();

                switch (e.getKeyCode()){
                    case KeyEvent.VK_UP:
                        if (dirActual != snakeModelo.Direccion.ABAJO)
                            modelo.setDireccionActual(snakeModelo.Direccion.ARRIBA);
                        break;
                    case KeyEvent.VK_DOWN:
                        if (dirActual != snakeModelo.Direccion.ARRIBA)
                            modelo.setDireccionActual(snakeModelo.Direccion.ABAJO);
                        break;
                    case KeyEvent.VK_LEFT:
                        if (dirActual != snakeModelo.Direccion.DERECHA)
                            modelo.setDireccionActual(snakeModelo.Direccion.IZQUIERDA);
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (dirActual != snakeModelo.Direccion.IZQUIERDA)
                            modelo.setDireccionActual(snakeModelo.Direccion.DERECHA);
                        break;
                }

            }

        });

        timer = new Timer(delayActual,e -> {
            modelo.actualizar();
            gestionarEstadoJuego();
        });
        timer.start();

    }
    // AQUI ES DONDE VOY A PONER EL FRAG DE PEDIR EL NOMBRE

    private void pedirNombre() {
        JPanel panel = new JPanel (new GridLayout(2, 1, 5, 5));

        JLabel etiqueta = new JLabel("Hola! Cuál es tu nombre?");
        etiqueta.setFont(new Font("Arial", Font.ITALIC, 16));
        etiqueta.setForeground(Color.RED);
        panel.add(etiqueta);

        JTextField campoNombre = new JTextField("", 20);
        campoNombre.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(campoNombre);

        JButton btnJugar = new JButton("¡Jugar! 🎮");
        btnJugar.setBackground(new Color(50, 205, 50));
        btnJugar.setForeground(Color.WHITE);
        btnJugar.setFont(new Font("Arial", Font.BOLD, 14));
        btnJugar.setFocusPainted(false);

        JButton btnSalir = new JButton("Salir");
        btnSalir.setBackground(Color.RED);
        btnSalir.setForeground(Color.WHITE);
        btnSalir.setFont(new Font("Arial", Font.BOLD, 14));
        btnSalir.setFocusPainted(false);


        Object[] botones = {btnJugar, btnSalir};


        int resultado = JOptionPane.showConfirmDialog(
                null,
                panel,
                "Bienvenido a snake",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (resultado == JOptionPane.OK_OPTION) {
            String nombre = campoNombre.getText().trim();
            nombreJugador = nombre.isEmpty() ? "Jugador" : nombre;
        } else {

            System.exit(0);
        }
    }


    private void gestionarEstadoJuego(){

        setTitle("Snake - " + nombreJugador + " | Punntuación: " + modelo.getPuntuacion());

        if(modelo.isGameOver()){
            timer.stop();
            reproducirSonido("/gameover.wav");
            SwingUtilities.invokeLater(this::mostrarGameOver);
            return;
        }

        if (modelo.getPuntuacion() > puntosAnteriores){
            puntosAnteriores = modelo.getPuntuacion();
            reproducirSonido("/comer.wav");

            if (delayActual > 50){
                delayActual -= 5;
                timer.setDelay(delayActual);
            }
        }

    }

    private void mostrarGameOver() {
        // Panel con mensaje centrado
        JPanel panel = new JPanel(new GridLayout(3, 1, 5, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));


        JLabel lblTitulo = new JLabel("¡GAME OVER!", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(200, 0, 0));

        JLabel lblNombre = new JLabel("Jugador: " + nombreJugador, SwingConstants.CENTER);
        lblNombre.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel lblPuntos = new JLabel(
                "Puntuación final: " + modelo.getPuntuacion(),
                SwingConstants.CENTER
        );
        lblPuntos.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(lblTitulo);
        panel.add(lblNombre);
        panel.add(lblPuntos);

        String[] opciones = {"🔄  Reintentar", "🚪  Salir"};

        int eleccion = JOptionPane.showOptionDialog(
                this,
                panel,
                "Fin del juego",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]   // botón por defecto
        );

        if (eleccion == JOptionPane.YES_OPTION) {
            reiniciarJuego();
        } else {
            System.exit(0);
        }
    }

    private void reiniciarJuego() {
        // Resetear el modelo
        modelo.reiniciar();

        // Resetear variables del controlador
        delayActual = 150;
        puntosAnteriores = 0;
        timer.setDelay(delayActual);

        setTitle("Snake  –  " + nombreJugador + "  |  Puntuación: 0");
        timer.restart();
    }

    private void reproducirSonido(String ruta){
        try {
            URL url = getClass().getResource(ruta);
            if (url != null){
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            }
        }catch (Exception e){
            System.err.println("No se encontró el audio: " + ruta);
        }
    }


    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new snakeControlador().setVisible(true);
        });
    }



}

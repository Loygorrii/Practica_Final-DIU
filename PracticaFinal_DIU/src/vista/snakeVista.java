package vista;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;
import modelo.snakeModelo;

public class snakeVista extends JPanel implements Observer {

    private final snakeModelo modelo;
    private static final int TAMAÑO_CELDA = 25;

    public snakeVista(snakeModelo modelo){
        this.modelo = modelo;

        setPreferredSize(new Dimension(snakeModelo.COLUMNAS * TAMAÑO_CELDA, snakeModelo.FILAS * TAMAÑO_CELDA));
        setBackground(Color.BLACK);

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(30,30,30));
        for (int i = 0; i <= snakeModelo.COLUMNAS; i++){
            g2d.drawLine(i * TAMAÑO_CELDA, 0, i * TAMAÑO_CELDA, snakeModelo.FILAS * TAMAÑO_CELDA);

        }
        for (int j = 0; j <= snakeModelo.FILAS; j++){
            g2d.drawLine(0, j * TAMAÑO_CELDA, snakeModelo.COLUMNAS * TAMAÑO_CELDA, j * TAMAÑO_CELDA);

        }

        Point comida = modelo.getComida();
        if(comida != null){
            g2d.setColor(new Color(237,28,36));
            g2d.fillOval(comida.x * TAMAÑO_CELDA + 1, comida.y * TAMAÑO_CELDA + 1, TAMAÑO_CELDA - 2, TAMAÑO_CELDA - 2);
        }

        ArrayList<Point> cuerpo = modelo.getCuerpo();
        for (int i = 0; i < cuerpo.size() ; i++) {
            Point segmento = cuerpo.get(i);

            if (i == 0){
                g2d.setColor(new Color(0,200,0));
            }else {
                g2d.setColor(new Color(34,177,76));
            }

            g2d.fillRect(segmento.x * TAMAÑO_CELDA + 1, segmento.y * TAMAÑO_CELDA + 1, TAMAÑO_CELDA - 2, TAMAÑO_CELDA - 2);

        }

        if(modelo.isGameOver()){
            g2d.setColor(new Color(0,0,0,180));
            g2d.fillRect(0,0,getWidth(),getHeight());

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            FontMetrics fm = g2d.getFontMetrics();
            String mensaje = "GAME OVER";

            int x = (getWidth() - fm.stringWidth(mensaje)) / 2;
            int y = (getHeight() /2) + fm.getAscent() / 4;
            g2d.drawString(mensaje,x,y);
        }

    }

    @Override
    public void update(Observable obs, Object arg) {
        repaint();

    }
}

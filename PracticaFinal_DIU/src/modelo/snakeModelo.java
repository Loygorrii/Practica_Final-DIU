package modelo;

import java.util.Observable;
import java.util.ArrayList;
import java.awt.Point;
import java.util.Random;

public class snakeModelo extends Observable{
    public static final int COLUMNAS = 20;
    public static final int FILAS = 20;

    private ArrayList<Point> cuerpo;
    private Point comida;
    private Direccion direccionActual;
    private int puntuacion;
    private boolean gameOver;

    public enum Direccion {
        ARRIBA, ABAJO, IZQUIERDA, DERECHA
    }

    public snakeModelo(){
        inicializarJuego();
    }

    public void inicializarJuego(){
        cuerpo  = new ArrayList<>();

        cuerpo.add(new Point(COLUMNAS / 2, FILAS / 2));
        cuerpo.add(new Point(COLUMNAS / 2, (FILAS / 2) + 1));
        cuerpo.add(new Point(COLUMNAS / 2, (FILAS / 2) + 1));

        direccionActual = Direccion.ARRIBA;
        puntuacion = 0;
        gameOver = false;

        generarComida();

        setChanged();
        notifyObservers();

    }

    public void generarComida(){
        Random rand = new Random();
        int x,y;
        do{
            x = rand.nextInt(COLUMNAS);
            y = rand.nextInt(FILAS);
        }while(cuerpo.contains(new Point(x,y)));

        comida = new Point(x,y);

    }

    public void actualizar(){
        if(gameOver) return;

        Point cabezaActual = cuerpo.get(0);
        Point nuevaCabeza = new Point(cabezaActual.x,cabezaActual.y);

        switch (direccionActual){
            case ARRIBA: nuevaCabeza.y--; break;
            case ABAJO: nuevaCabeza.y++; break;
            case IZQUIERDA: nuevaCabeza.x--; break;
            case DERECHA: nuevaCabeza.x++; break;
        }

        if(nuevaCabeza.x < 0 || nuevaCabeza.x >= COLUMNAS ||
           nuevaCabeza.y < 0 || nuevaCabeza.y >= FILAS ||
           cuerpo.contains(nuevaCabeza)){

            gameOver = true;
            setChanged();
            notifyObservers();
            return;
        }

        cuerpo.add(0, nuevaCabeza);

        if(nuevaCabeza.equals(comida)){
            puntuacion += 10;
            generarComida();
        }else{
            cuerpo.remove(cuerpo.size() - 1);
        }

        setChanged();
        notifyObservers();

    }

    public ArrayList<Point> getCuerpo() {
        return cuerpo;
    }

    public Point getComida() {
        return comida;
    }

    public Direccion getDireccionActual() {
        return direccionActual;
    }

    public void setDireccionActual(Direccion direccionActual) {
        this.direccionActual = direccionActual;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void reiniciar(){
        inicializarJuego();  // LLAMO A LA FUNCION INICIAR COMO REINICIAR
    }
}

package modelo;

import java.io.Serializable;

public class Configuracion implements Serializable {
    private static final long serialVersionUID = 1L;

    private int capacidadCarros;
    private int capacidadMotos;
    private String nombreParqueadero;

    public Configuracion() {
        this.capacidadCarros = 25;  // Ejemplo por defecto
        this.capacidadMotos = 25;   // Ejemplo por defecto
        this.nombreParqueadero = "Parqueadero Central";
    }

    public Configuracion(int capacidadCarros, int capacidadMotos, String nombreParqueadero) {
        this.capacidadCarros = capacidadCarros;
        this.capacidadMotos = capacidadMotos;
        this.nombreParqueadero = nombreParqueadero;
    }

    public int getCapacidadCarros() {
        return capacidadCarros;
    }

    public void setCapacidadCarros(int capacidadCarros) {
        this.capacidadCarros = capacidadCarros;
    }

    public int getCapacidadMotos() {
        return capacidadMotos;
    }

    public void setCapacidadMotos(int capacidadMotos) {
        this.capacidadMotos = capacidadMotos;
    }

    public String getNombreParqueadero() {
        return nombreParqueadero;
    }

    public void setNombreParqueadero(String nombreParqueadero) {
        this.nombreParqueadero = nombreParqueadero;
    }

    @Override
    public String toString() {
        return "Configuracion{" +
                "capacidadCarros=" + capacidadCarros +
                ", capacidadMotos=" + capacidadMotos +
                ", nombreParqueadero='" + nombreParqueadero + '\'' +
                '}';
    }
}

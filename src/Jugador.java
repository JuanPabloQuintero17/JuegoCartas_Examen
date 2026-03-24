import java.util.Random;

import javax.swing.JPanel;

public class Jugador {

    private final int TOTAL_CARTAS = 10;
    private final int MARGEN_SUPERIOR = 10;
    private final int MARGEN_IZQUIERDA = 10;
    private final int DISTANCIA = 40;

    private Carta[] cartas = new Carta[TOTAL_CARTAS];
    private Random r = new Random();

    public void repartir() {
        for (int i = 0; i < cartas.length; i++) {
            cartas[i] = new Carta(r);
        }
    }

    public void mostrar(JPanel pnl) {
        pnl.removeAll();
        int posicion = MARGEN_IZQUIERDA + DISTANCIA * (TOTAL_CARTAS - 1);
        for (Carta carta : cartas) {
            carta.mostrar(pnl, posicion, MARGEN_SUPERIOR);
            posicion -= DISTANCIA;
        }
        pnl.repaint();
    }

    public String getGrupos() {
        if (cartas[0] == null) {
            return "No se han repartido cartas";
        }

        int[] contadores = new int[NombreCarta.values().length];

        for (Carta carta : cartas) {
            contadores[carta.getNombre().ordinal()]++;
        }

        String resultado = "";
        for (int i = 0; i < contadores.length; i++) {
            if (contadores[i] >= 2) {
                resultado += Grupo.values()[contadores[i]] + " de " + NombreCarta.values()[i] + "\n";

            }
        }

        return resultado.isEmpty() ? "No se encontraron grupos" : "Se encontraron los siguientes grupos:\n" + resultado;
    }
    
    public String getEscaleras() {
        if (cartas[0] == null) {
            return "";
        }

        String resultado = "";
        
        int[][] tablero = new int[Pinta.values().length][NombreCarta.values().length];

        
        for (Carta carta : cartas) {
            tablero[carta.getPinta().ordinal()][carta.getNombre().ordinal()] = 1;
        }

        
        for (int p = 0; p < Pinta.values().length; p++) { 
            int contador = 0;
            for (int v = 0; v < NombreCarta.values().length; v++) { 
                if (tablero[p][v] == 1) {
                    contador++;
                } else {
                    if (contador >= 2) {
                        NombreCarta inicio = NombreCarta.values()[v - contador];
                        NombreCarta fin = NombreCarta.values()[v - 1];
                        resultado += Grupo.values()[contador] + " de " + Pinta.values()[p] + " de " + inicio + " a " + fin + "\n";
                    }
                    contador = 0;
                }
            }
            
            if (contador >= 2) {
                NombreCarta inicio = NombreCarta.values()[NombreCarta.values().length - contador];
                NombreCarta fin = NombreCarta.values()[NombreCarta.values().length - 1];
                resultado += Grupo.values()[contador] + " de " + Pinta.values()[p] + " de " + inicio + " a " + fin + "\n";
            }
        }
        return resultado.isEmpty() ? "" : "Se encontraron escaleras:\n" + resultado;
    }

    public String getPuntaje() {
        if (cartas[0] == null) return "0";

        boolean[] usada = new boolean[TOTAL_CARTAS];

        
        int[] contadores = new int[NombreCarta.values().length];
        for (Carta c : cartas) contadores[c.getNombre().ordinal()]++;
        for (int i = 0; i < cartas.length; i++) {
            if (contadores[cartas[i].getNombre().ordinal()] >= 2) usada[i] = true;
        }
        
        int[][] tablero = new int[Pinta.values().length][NombreCarta.values().length];
        for (Carta c : cartas) tablero[c.getPinta().ordinal()][c.getNombre().ordinal()] = 1;

        for (int p = 0; p < Pinta.values().length; p++) {
            int cEsc = 0;
            for (int v = 0; v < NombreCarta.values().length; v++) {
                if (tablero[p][v] == 1) {
                    cEsc++;
                } else {
                    if (cEsc >= 2) marcarCartasUsadas(usada, p, v - cEsc, v - 1);
                    cEsc = 0;
                }
            }
            if (cEsc >= 2) {
                int ult = NombreCarta.values().length - 1;
                marcarCartasUsadas(usada, p, ult - (cEsc - 1), ult);
            }
        }

        int total = 0;
        String sobran = "Sobran:\n";
        boolean haySobrantes = false;

        for (int i = 0; i < cartas.length; i++) {
            if (!usada[i]) {
                NombreCarta n = cartas[i].getNombre();
                String nombreBonito = n.toString().substring(0, 1) + n.toString().substring(1).toLowerCase();
                String pintaBonita = cartas[i].getPinta().toString().substring(0, 1) + cartas[i].getPinta().toString().substring(1).toLowerCase();
                
                sobran += nombreBonito + " de " + pintaBonita + "\n";
                
                if (n == NombreCarta.AS || n.ordinal() >= 10) total += 10;
                else total += (n.ordinal() + 1);
                
                haySobrantes = true;
            }
        }

        if (!haySobrantes) sobran += "Ninguna\n";

        return "\n" + sobran + "\nPuntos:\n" + total;
    }
    
    private void marcarCartasUsadas(boolean[] usada, int pintaOrdinal, int inicio, int fin) {
        for (int i = 0; i < cartas.length; i++) {
            int vOrdinal = cartas[i].getNombre().ordinal();
            int pOrdinal = cartas[i].getPinta().ordinal();
            
            if (pOrdinal == pintaOrdinal && vOrdinal >= inicio && vOrdinal <= fin) {
                usada[i] = true;
            }
        }
    }
}    

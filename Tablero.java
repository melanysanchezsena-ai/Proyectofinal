
public class Tablero {
	
	    private int tamanio = 8;
	    private char[][] matriz;

	    public Tablero() {
	        matriz = new char[tamanio][tamanio];
	        limpiarTablero();
	    }

	    public void limpiarTablero() {
	        for (int i = 0; i < tamanio; i++) {
	            for (int j = 0; j < tamanio; j++) {
	                matriz[i][j] = '~';
	            }
	        }
	    }

	    public char getCasilla(int f, int c) {
	        return matriz[f][c];
	    }

	    public void setCasilla(int f, int c, char valor) {
	        matriz[f][c] = valor;
	    }

	    public void dibujarMapaFlota() {
	        System.out.println("\n               🗺️  MAPA SECRETO DE TU FLOTA\n               0    1    2    3    4    5    6    7");
	        System.out.println("             ╔════════════════════════════════════════╗");
	        for (int i = 0; i < tamanio; i++) {
	            System.out.print("           " + i + " ║ ");
	            for (int j = 0; j < tamanio; j++) {
	                System.out.print(matriz[i][j] + "    ");
	            }
	            System.out.println("║");
	        }
	        System.out.println("             ╚════════════════════════════════════════╝");
	    }

	    public void dibujarRadar() {
	        System.out.println("\n               🌐 PANTALLA TÁCTICA DEL RADAR\n               0    1    2    3    4    5    6    7");
	        System.out.println("             ╔════════════════════════════════════════╗");
	        for (int i = 0; i < tamanio; i++) {
	            System.out.print("           " + i + " ║ ");
	            for (int j = 0; j < tamanio; j++) {
	                System.out.print(matriz[i][j] + "    ");
	            }
	            System.out.println("║");
	        }
	        System.out.println("             ╚════════════════════════════════════════╝");
	    }
	}
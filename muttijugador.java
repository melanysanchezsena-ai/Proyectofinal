import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class muttijugador {
	    private static final int PUERTO = 65432;
	    private static char[][] miTablero = new char[5][5];
	    private static char[][] tableroRivalOculto = new char[5][5];

	    public static void main(String[] args) {
	        inicializarTableros();
	        Scanner teclado = new Scanner(System.in);

	        System.out.print("Introduce la IP de la computadora rival (Servidor): ");
	        String ipServidor = teclado.next();

	        try (Socket conexion = new Socket(ipServidor, PUERTO)) {
	            System.out.println("¡Conectado al rival!");

	            BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
	            PrintWriter salida = new PrintWriter(conexion.getOutputStream(), true);

	            // Colocación del barco
	            System.out.println("\nColoca tu barco (Formato: fila columna, ej: 4 1):");
	            mostrarTablero(miTablero);
	            int bFila = teclado.nextInt();
	            int bCol = teclado.nextInt();
	            miTablero[bFila][bCol] = 'B';

	            // Sincronización de inicio
	            entrada.readLine(); // Espera a que el servidor esté listo
	            salida.println("Listo");

	            boolean miTurno = false; // El cliente va de segundo
	            int barcosRival = 1;
	            int misBarcos = 1;

	            while (misBarcos > 0 && barcosRival > 0) {
	                if (miTurno) {
	                    System.out.println("\n--- TU TURNO ---");
	                    mostrarTablero(tableroRivalOculto);
	                    System.out.print("Ingresa fila y columna para disparar (ej: 3 3): ");
	                    int dFila = teclado.nextInt();
	                    int dCol = teclado.nextInt();

	                    salida.println(dFila + " " + dCol);
	                    String resultado = entrada.readLine();

	                    if (resultado.equals("AGUA")) {
	                        System.out.println("¡Agua!");
	                        tableroRivalOculto[dFila][dCol] = 'O';
	                        miTurno = false;
	                    } else if (resultado.equals("TOCADO")) {
	                        System.out.println("¡Hundido!");
	                        tableroRivalOculto[dFila][dCol] = 'X';
	                        barcosRival--;
	                    }
	                } else {
	                    System.out.println("\n--- TURNO DEL RIVAL (Esperando)... ---");
	                    String[] disparoRival = entrada.readLine().split(" ");
	                    int drFila = Integer.parseInt(disparoRival[0]);
	                    int drCol = Integer.parseInt(disparoRival[1]);

	                    if (miTablero[drFila][drCol] == 'B') {
	                        System.out.println("¡Te dieron en " + drFila + " " + drCol + "!");
	                        miTablero[drFila][drCol] = 'X';
	                        salida.println("TOCADO");
	                        misBarcos--;
	                    } else {
	                        System.out.println("El rival disparó a " + drFila + " " + drCol + " y cayó al agua.");
	                        miTablero[drFila][drCol] = 'O';
	                        salida.println("AGUA");
	                        miTurno = true;
	                    }
	                }
	            }

	            if (misBarcos == 0) {
	                System.out.println("\n¡Has perdido! El rival hundió tu flota.");
	            } else {
	                System.out.println("\n¡VICTORIA! Has hundido la flota rival.");
	            }

	        } catch (IOException e) {
	            System.out.println("Error en el cliente: " + e.getMessage());
	        }
	        teclado.close();
	    }

	    private static void inicializarTableros() {
	        for (int i = 0; i < 5; i++) {
	            for (int j = 0; j < 5; j++) {
	                miTablero[i][j] = '~';
	                tableroRivalOculto[i][j] = '~';
	            }
	        }
	    }

	    private static void mostrarTablero(char[][] tablero) {
	        System.out.println("  0 1 2 3 4");
	        for (int i = 0; i < 5; i++) {
	            System.out.print(i + " ");
	            for (int j = 0; j < 5; j++) {
	                System.out.print(tablero[i][j] + " ");
	            }
	            System.out.println();
	        }
	    }
	}
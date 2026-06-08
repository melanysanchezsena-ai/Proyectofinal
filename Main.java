import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Main {
    private static final int TAMANIO = 8;
    
    // Único Scanner corregido y limpio para todo el programa
    private static Scanner scanner = new Scanner(System.in);
    
    // Tableros de juego dinámicos con caracteres estándar seguros
    private static char[][] barcosJ1 = new char[TAMANIO][TAMANIO];
    private static char[][] barcosJ2 = new char[TAMANIO][TAMANIO];
    private static char[][] disparosJ1 = new char[TAMANIO][TAMANIO];
    private static char[][] disparosJ2 = new char[TAMANIO][TAMANIO];
    
    // Datos de la partida
    private static String jugador1 = "Jefe 1";
    private static String jugador2 = "Jefe 2";
    private static int barcosRestantesJ1 = 3;
    private static int barcosRestantesJ2 = 3;
    private static int scoreJ1 = 1000;
    private static int scoreJ2 = 1000;

    // Representación de la flota (B = Barco)
    private static final char[] FLOTA = {'B', 'B', 'B'};

    // Colores ANSI para la consola marina
    private static final String RESET = "\u001B[0m";
    private static final String ROJO = "\u001B[31m";
    private static final String VERDE = "\u001B[32m";
    private static final String AZUL_MARINO = "\u001B[34m"; 
    private static final String CIAN = "\u001B[36m";
    private static final String AMARILLO = "\u001B[33m";

    public static void main(String[] args) {
        imprimirLetreroPrincipal();
        imprimirLetreroBienvenida();
        
        System.out.print("\n [SISTEMA] Nombre del Jefe 1: ");
        jugador1 = registrarNombre("Jugador 1");
        System.out.print(" [SISTEMA] Nombre del Jefe 2: ");
        jugador2 = registrarNombre("Jugador 2");

        int opcion;
        do {
            System.out.println(AZUL_MARINO + "\n ╔═════════════════════════════════════════════════════════════════════╗");
            System.out.printf(" ║   SALA TÁCTICA VIRTUAL - %s VS %s ║\n", centroTexto(jugador1.toUpperCase(), 16), centroTexto(jugador2.toUpperCase(), 16));
            System.out.println(" ╠═════════════════════════════════════════════════════════════════════╣");
            System.out.println(" ║                                                                     ║");
            System.out.println(" ║   [1] ⚔️  DESPLEGAR FLOTAS E INICIAR BATALLA                        ║");
            System.out.println(" ║   [2] 📜 MANUAL DE ESTRATEGIA Y REGLAS                              ║");
            System.out.println(" ║   [3] APAGAR TERMINAL  SIMBOLOGÍA: ║");
            System.out.println(" ║                                                                     ║");
            System.out.println(" ╚═════════════════════════════════════════════════════════════════════╝" + RESET);
            System.out.print("\n Seleccionen un comando: ");
            
            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    iniciarModoVersus();
                    break;
                case 2:
                    mostrarInstrucciones();
                    break;
                case 3:
                    System.out.println(ROJO + "\n [SISTEMA] Apagando radares... ¡Buen viaje, capitanes! " + RESET);
                    break;
                default:
                    System.out.println(ROJO + "\n [ERROR] Opción incorrecta." + RESET);
            }
        } while (opcion != 3);
    }

    private static void iniciarModoVersus() {
        barcosRestantesJ1 = 3;
        barcosRestantesJ2 = 3;
        scoreJ1 = 1000;
        scoreJ2 = 1000;
        inicializarTableros();

        // Configuración J1
        limpiarPantallaEfecto();
        simularEscaneoRadar();
        System.out.println(VERDE + "\n [FASE DE DESPLIEGUE] - COMANDANTE: " + jugador1.toUpperCase() + RESET);
        System.out.println(" ATENCIÓN: " + jugador2 + ", ¡no mires la pantalla!");
        colocarBarcosManual(barcosJ1);

        // Configuración J2
        limpiarPantallaEfecto();
        simularEscaneoRadar();
        System.out.println(VERDE + "\n [FASE DE DESPLIEGUE] - COMANDANTE: " + jugador2.toUpperCase() + RESET);
        System.out.println(" ATENCIÓN: " + jugador1 + ", ¡no mires la pantalla!");
        colocarBarcosManual(barcosJ2);

        // Combate
        limpiarPantallaEfecto();
        imprimirLetreroBatalla();
        pausaDinamica(1200);

        boolean turnoJ1 = true;
        while (barcosRestantesJ1 > 0 && barcosRestantesJ2 > 0) {
            if (turnoJ1) {
                ejecutarTurno(jugador1, jugador2, disparosJ1, barcosJ2, true);
                if (barcosRestantesJ2 == 0) break;
            } else {
                ejecutarTurno(jugador2, jugador1, disparosJ2, barcosJ1, false);
            }
            turnoJ1 = !turnoJ1;
        }

        // Victoria
        String ganador = (barcosRestantesJ2 == 0) ? jugador1 : jugador2;
        int scoreGanador = (barcosRestantesJ2 == 0) ? scoreJ1 : scoreJ2;
        
        imprimirLetreroVictoria();
        System.out.println(VERDE + " ¡LA FLOTA ENEMIGA HA SIDO COMPLETAMENTE HUNDIDA POR EL COMANDANTE " + ganador.toUpperCase() + "! " + RESET);
        System.out.println(AMARILLO + " SCORE NAVAL FINAL: " + (scoreGanador < 0 ? 0 : scoreGanador) + " PUNTOS." + RESET);
    }

    private static void colocarBarcosManual(char[][] tableroBarcos) {
        int colocados = 0;
        while (colocados < 3) {
            dibujarMapaConfiguracion(tableroBarcos);
            System.out.println("\n 📍 Ubicando unidad: " + AMARILLO + (colocados + 1) + " / 3" + RESET);
            System.out.print(" Fila (0-7): ");
            int f = leerCoordenada();
            System.out.print(" Columna (0-7): ");
            int c = leerCoordenada();

            if (tableroBarcos[f][c] == '~') {
                tableroBarcos[f][c] = FLOTA[colocados]; 
                colocados++;
                System.out.println(VERDE + "   ¡Nave anclada!" + RESET);
                pausaDinamica(600);
            } else {
                System.out.println(ROJO + "   [ALERTA] Ya tienes un barco en esa coordenada." + RESET);
                pausaDinamica(1000);
            }
        }
        dibujarMapaConfiguracion(tableroBarcos);
        System.out.println("\n ¡Flota lista! Presiona ENTER para continuar...");
        scanner.nextLine();
    }

    private static void ejecutarTurno(String atacante, String defensor, char[][] tableroDisparos, char[][] tableroBarcosDefensor, boolean esJ1) {
        System.out.println(AZUL_MARINO + "\n RADAR DE ATAQUE ACTIVO: " + atacante.toUpperCase() + RESET);
        dibujarTableroRadar(tableroDisparos);
        
        System.out.printf(" Score de Honor Actual: " + AMARILLO + "%d\n" + RESET, (esJ1 ? scoreJ1 : scoreJ2));
        
        boolean disparoValido = false;
        while (!disparoValido) {
            System.out.print(" Fila (0-7): ");
            int fila = leerCoordenada();
            System.out.print(" Columna (0-7): ");
            int columna = leerCoordenada();

            if (tableroDisparos[fila][columna] == '~') {
                disparoValido = true;
                
                System.out.print(AMARILLO + " Lanzando misil: [" + RESET);
                for (int i = 0; i < 6; i++) {
                    System.out.print("=");
                    pausaDinamica(100);
                }
                System.out.println(AMARILLO + ">]" + RESET);

                char casillaEnemiga = tableroBarcosDefensor[fila][columna];
                if (casillaEnemiga == 'B') {
                    System.out.println(ROJO + "\n   [X] ¡IMPACTO DIRECTO! Destruiste una nave enemiga." + RESET);
                    tableroDisparos[fila][columna] = 'X';
                    tableroBarcosDefensor[fila][columna] = 'X';
                    if (esJ1) barcosRestantesJ2--; else barcosRestantesJ1--;
                } else {
                    System.out.println(CIAN + "\n   [O] AGUA. El misil cayó en el océano. (-50 pts)" + RESET);
                    tableroDisparos[fila][columna] = 'O';
                    if (esJ1) scoreJ1 -= 50; else scoreJ2 -= 50;
                }
            } else {
                System.out.println(ROJO + "   Ya disparaste en ese lugar, Capitán." + RESET);
            }
        }
        
        System.out.println("\n Presione ENTER para pasar el turno...");
        scanner.nextLine();
        limpiarPantallaEfecto();
    }

    private static void dibujarTableroRadar(char[][] matriz) {
        System.out.println(AZUL_MARINO + "\n               PANTALLA TÁCTICA DEL RADAR" + RESET);
        System.out.println("               0    1    2    3    4    5    6    7");
        System.out.println(AZUL_MARINO + "             ╔════════════════════════════════════════╗" + RESET);
        for (int i = 0; i < TAMANIO; i++) {
            System.out.print("           " + i + AZUL_MARINO + " ║ " + RESET);
            for (int j = 0; j < TAMANIO; j++) {
                if (matriz[i][j] == 'X') {
                    System.out.print(ROJO + "X" + RESET + "    ");
                } else if (matriz[i][j] == 'O') {
                    System.out.print(CIAN + "O" + RESET + "    ");
                } else {
                    System.out.print(matriz[i][j] + "    ");
                }
            }
            System.out.println(AZUL_MARINO + "║" + RESET);
        }
        System.out.println(AZUL_MARINO + "             ╚════════════════════════════════════════╝" + RESET);
    }

    private static void dibujarMapaConfiguracion(char[][] matriz) {
        System.out.println(VERDE + "\n               MAPA SECRETO DE TU FLOTA" + RESET);
        System.out.println("               0    1    2    3    4    5    6    7");
        System.out.println(VERDE + "             ╔════════════════════════════════════════╗" + RESET);
        for (int i = 0; i < TAMANIO; i++) {
            System.out.print("           " + i + VERDE + " ║ " + RESET);
            for (int j = 0; j < TAMANIO; j++) {
                if (matriz[i][j] == 'B') {
                    System.out.print(VERDE + "B" + RESET + "    ");
                } else {
                    System.out.print(matriz[i][j] + "    ");
                }
            }
            System.out.println(VERDE + "║" + RESET);
        }
        System.out.println(VERDE + "             ╚════════════════════════════════════════╝" + RESET);
    }

    private static void simularEscaneoRadar() {
        System.out.print(AZUL_MARINO + " Sincronizando coordenadas satelitales");
        for (int i = 0; i < 3; i++) {
            System.out.print(".");
            pausaDinamica(150);
        }
        System.out.println(" [OK]" + RESET);
    }

    private static void inicializarTableros() {
        for (int i = 0; i < TAMANIO; i++) {
            for (int j = 0; j < TAMANIO; j++) {
                barcosJ1[i][j] = '~'; barcosJ2[i][j] = '~';
                disparosJ1[i][j] = '~'; disparosJ2[i][j] = '~';
            }
        }
    }

    private static String registrarNombre(String defecto) {
        String entrada = scanner.nextLine().trim();
        return entrada.isEmpty() ? defecto : entrada;
    }

    private static void mostrarInstrucciones() {
        System.out.println(AMARILLO + "\n ======================= MANUAL DE OPERACIONES TÁCTICAS =======================");
        System.out.println("  1. FASE DE DESPLIEGUE: Cada jugador posiciona en secreto 3 naves [B].");
        System.out.println("  2. FASE DE FUEGO: Por turnos alternos, intentarán adivinar las coordenadas del rival.");
        System.out.println("  3. SIMBOLOGÍA: B = Tus barcos, X = Impacto acertado, O = Caída al agua.");
        System.out.println(" ===================================================================================" + RESET);
    }

    private static void imprimirLetreroPrincipal() {
        System.out.println(AZUL_MARINO + "\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│  ██████╗  █████╗ ████████╗ █████╗ ██╗     ██╗      █████╗                   │");
        System.out.println("│  ██╔══██╗██╔══██╗╚══██╔══╝██╔══██╗██║     ██║     ██╔══██╗                  │");
        System.out.println("│  ██████╔╝███████║   ██║   ███████║██║     ██║     ███████║                  │");
        System.out.println("│  ██╔══██╗██╔══██║   ██║   ██╔══██║██║     ██║     ██╔══██║                  │");
        System.out.println("│  ██████╔╝██║  ██║   ██║   ██║  ██║███████╗███████╗██║  ██║                  │");
        System.out.println("│  ╚══════╝ ╚═╝  ╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝╚═╝  ╚═╝                  │");
        System.out.println("│                                                                             │");
        System.out.println("│           ███╗   ██╗ █████╗ ██╗   ██╗ █████╗ ██╗                            │");
        System.out.println("│           ████╗  ██║██╔══██╗██║   ██║██╔══██╗██║                            │");
        System.out.println("│           ██╔██╗ ██║███████║██║   ██║███████║██║                            │");
        System.out.println("│           ██║╚██╗██║██╔══██║╚██╗ ██╔╝██╔══██║██║                            │");
        System.out.println("│           ██║ ╚████║██║  ██║ ╚████╔╝ ██║  ██║███████╗                       │");
        System.out.println("│           ╚═╝  ╚═══╝╚═╝  ╚═╝  ╚═══╝  ╚═╝  ╚═╝╚══════╝                       │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘" + RESET);
    }

    private static void imprimirLetreroBienvenida() {
        System.out.println(AZUL_MARINO + " ══════════════════════════════════════════════════════════════════════════════" + RESET);
        System.out.println(AMARILLO + "     ██████╗ ██╗███████╗███╗   ██╗██╗   ██╗███████╗███╗   ██╗██╗██████╗  ██████╗   ");
        System.out.println(AMARILLO + "     ██╔══██╗██║██╔════╝████╗  ██║██║   ██║██╔════╝████╗  ██║██║██╔══██╗██╔═══██╗");
        System.out.println(AMARILLO + "     ██████╔╝██║█████╗  ██╔██╗ ██║██║   ██║█████╗  ██╔██╗ ██║██║██║  ██║██║   ██║");
        System.out.println(AMARILLO + "     ██╔══██╗██║██╔══╝  ██║╚██╗██║╚██╗ ██╔╝██╔══╝  ██║╚██╗██║██║██║  ██║██║   ██║");
        System.out.println(AMARILLO + "     ██████╔╝██║███████╗██║ ╚████║ ╚████╔╝ ███████╗██║ ╚████║██║██████╔╝╚██████╔╝");
        System.out.println(AMARILLO + "     ╚══════╝ ╚═╝╚══════╝╚═╝  ╚═══╝  ╚═══╝  ╚══════╝╚═╝  ╚═══╝╚═╝╚═════╝  ╚═════╝ " + RESET);
        System.out.println(AZUL_MARINO + " ══════════════════════════════════════════════════════════════════════════════" + RESET);
    }

    private static void imprimirLetreroBatalla() {
        System.out.println(ROJO + "\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│            ██████╗  █████╗ ████████╗ █████╗ ██╗     ██╗      █████╗         │");
        System.out.println("│            ██╔══██╗██╔══██╗╚══██╔══╝██╔══██╗██║     ██║     ██╔══██╗        │");
        System.out.println("│            ██████╔╝███████║   ██║   ███████║██║     ██║     ███████║        │");
        System.out.println("│            ██╔══██╗██╔══██║   ██║   ██╔══██║██║     ██║     ██╔══██║        │");
        System.out.println("│            ██████╔╝██║  ██║   ██║   ██║  ██║███████╗███████╗██║  ██║        │");
        System.out.println("│            ╚══════╝ ╚═╝  ╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝╚═╝  ╚═╝        │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘" + RESET);
    }

    private static void imprimirLetreroVictoria() {
        System.out.println(VERDE + "\n┌─────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("│     ██╗   ██╗██╗ ██████╗████████╗ ██████╗ ██████╗ ██╗  █████╗               │");
        System.out.println("│     ╚██╗ ██╔╝██║██╔════╝╚══██╔══╝██╔═══██╗██╔══██╗██║██╔══██╗              │");
        System.out.println("│      ╚████╔╝ ██║██║        ██║   ██║   ██║██████╔╝██║███████║              │");
        System.out.println("│       ╚██╔╝  ██║██║        ██║   ██║   ██║██╔══██╗██║██╔══██║              │");
        System.out.println("│        ██║   ██║╚██████╗   ██║   ╚██████╔╝██║  ██║██║██║  ██║              │");
        System.out.println("│        ╚═╝   ╚═╝ ╚══════╝   ╚═╝    ╚═════╝ ╚═╝  ╚═╝╚═╝╚═╝  ╚═╝              │");
        System.out.println("└─────────────────────────────────────────────────────────────────────────────┘" + RESET);
    }

    private static int leerEntero() {
        while (!scanner.hasNextInt()) {
            System.out.print(ROJO + " ❌ [ERROR] Entrada inválida. Ingrese un número entero: " + RESET);
            scanner.next();
        }
        int num = scanner.nextInt();
        scanner.nextLine(); 
        return num;
    }

    private static int leerCoordenada() {
        int valor = leerEntero();
        while (valor < 0 || valor >= TAMANIO) {
            System.out.print(ROJO + " ❌ [ERROR] Cuadrante inválido (0-7). Pruebe otra vez: " + RESET);
            valor = leerEntero();
        }
        return valor;
    }

    private static void limpiarPantallaEfecto() {
        for (int i = 0; i < 40; i++) System.out.println();
    }

    private static void pausaDinamica(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            // Seguro
        }
    }

    private static String centroTexto(String texto, int espacio) {
        if (texto.length() >= espacio) return texto.substring(0, espacio);
        int restante = espacio - texto.length();
        int izq = restante / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < izq; i++) sb.append(" ");
        sb.append(texto);
        while (sb.length() < espacio) sb.append(" ");
        return sb.toString();
    }
}


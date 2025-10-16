import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Logistica {

    // Constante para definir el número de depósitos y camiones.
    private static final int NUM_DEPOSITOS = 12;

    public static void main(String[] args) {
        // --- PASO 1: Construir la matriz de distancias ---
        // Tal como se pide en el punto 1 del ejercicio.
        int[][] matrizDistancias = generarMatrizDistancias(NUM_DEPOSITOS);
        System.out.println("Matriz de Distancias generada (" + NUM_DEPOSITOS + "x" + NUM_DEPOSITOS + ")");
        imprimirMatriz(matrizDistancias);

        // --- RESOLVIENDO EL PROBLEMA DE LA ASIGNACIÓN ---
        System.out.println("\n--- 1. Problema de la Asignación ---");

        // a) Implementación con Fuerza Bruta 
        // La Fuerza Bruta prueba todas las combinaciones posibles, es un enfoque de "Búsqueda Exhaustiva".
        resolverAsignacionFuerzaBruta(matrizDistancias);

        // b) Implementación con Reducción y Conquista 
        // Usaremos una heurística voraz que se alinea con la idea de "Reducir y Conquistar".
        // En cada paso, tomamos la mejor decisión posible y reducimos el tamaño del problema. 
        resolverAsignacionReduccionYConquista(matrizDistancias);


        // --- RESOLVIENDO EL PROBLEMA DEL VIAJANTE (TSP) ---
        System.out.println("\n--- 2. Problema del Viajante (TSP) ---");
        
        // a) Implementación con Fuerza Bruta 
        // Al igual que en la asignación, probamos todas las rutas posibles.
        resolverTSPFuerzaBruta(matrizDistancias);

        // b) Heurística basada en Insertion Sort 
        // Este enfoque construye la ruta de forma incremental, similar a como Insertion Sort ordena un arreglo.
        // Se inserta un nuevo depósito en la mejor posición de una ruta ya existente. 
        resolverTSPInsercion(matrizDistancias);
        
        // c) Algoritmo Divide y Vencerás con Branch and Bound
        // Este método divide el problema de encontrar una ruta en subproblemas más pequeños.
        // Branch and Bound "poda" las ramas que no pueden llevar a una solución óptima, evitando cálculos inútiles.
        resolverTSPBranchAndBound(matrizDistancias);
    }

    /**
     * Genera una matriz simétrica de distancias aleatorias.
     */
    public static int[][] generarMatrizDistancias(int n) {
        // Se crea una matriz cuadrada para almacenar las distancias.
        int[][] matriz = new int[n][n];
        // Se utiliza un generador de números aleatorios.
        Random rand = new Random();
        // Se itera sobre cada celda de la matriz.
        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {
                if (i == j) {
                    // La distancia de un depósito a sí mismo es 0.
                    matriz[i][j] = 0;
                } else {
                    // Se genera una distancia aleatoria (ej. entre 10 y 100).
                    int distancia = rand.nextInt(91) + 10;
                    // La matriz es simétrica (distancia A->B es igual a B->A).
                    matriz[i][j] = distancia;
                    matriz[j][i] = distancia;
                }
            }
        }
        return matriz;
    }

    /**
     * Imprime una matriz en consola para visualización.
     */
    public static void imprimirMatriz(int[][] matriz) {
        for (int[] fila : matriz) {
            System.out.println(Arrays.toString(fila));
        }
    }

    // --- MÉTODOS PARA EL PROBLEMA DE LA ASIGNACIÓN ---

    public static void resolverAsignacionFuerzaBruta(int[][] matriz) {
        System.out.println("\nResolviendo Asignación con Fuerza Bruta...");
        long startTime = System.currentTimeMillis();

        // Lista para generar permutaciones de los depósitos.
        ArrayList<Integer> depositos = new ArrayList<>();
        for (int i = 0; i < NUM_DEPOSITOS; i++) depositos.add(i);

        // Variables para guardar la mejor solución.
        int[] mejorAsignacion = new int[NUM_DEPOSITOS];
        int costoMinimo = Integer.MAX_VALUE;

        // Generamos todas las permutaciones posibles.
        PermutacionAsignacion p = new PermutacionAsignacion();
        p.permutar(depositos, 0, matriz, mejorAsignacion, new int[] {costoMinimo});
        costoMinimo = p.costoMinimoGlobal[0];

        long endTime = System.currentTimeMillis();

        // Reporte de resultados como pide el práctico.
        System.out.println("Asignación Óptima (Fuerza Bruta): " + Arrays.toString(mejorAsignacion));
        System.out.println("Costo Mínimo: " + costoMinimo);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }

    public static void resolverAsignacionReduccionYConquista(int[][] matriz) {
        System.out.println("\nResolviendo Asignación con Heurística (Reducción y Conquista)...");
        long startTime = System.currentTimeMillis();

        // Copiamos la matriz para no modificar la original.
        int[][] matrizCopia = new int[NUM_DEPOSITOS][NUM_DEPOSITOS];
        for (int i = 0; i < NUM_DEPOSITOS; i++) {
            matrizCopia[i] = Arrays.copyOf(matriz[i], NUM_DEPOSITOS);
        }

        // Arrays para registrar las asignaciones.
        int[] asignacion = new int[NUM_DEPOSITOS];
        boolean[] camionAsignado = new boolean[NUM_DEPOSITOS];
        boolean[] depositoAsignado = new boolean[NUM_DEPOSITOS];
        int costoTotal = 0;
        int asignacionesHechas = 0;

        // Este es el ciclo de "Reducir y Conquistar".
        while (asignacionesHechas < NUM_DEPOSITOS) {
            int mejorCamion = -1, mejorDeposito = -1;
            int costoMinimo = Integer.MAX_VALUE;

            // 1. Encontrar la asignación más barata posible entre los recursos disponibles.
            for (int i = 0; i < NUM_DEPOSITOS; i++) {
                if (!camionAsignado[i]) {
                    for (int j = 0; j < NUM_DEPOSITOS; j++) {
                        if (!depositoAsignado[j] && matrizCopia[i][j] < costoMinimo) {
                            costoMinimo = matrizCopia[i][j];
                            mejorCamion = i;
                            mejorDeposito = j;
                        }
                    }
                }
            }
            
            // 2. Realizar la asignación y actualizar el costo.
            if (mejorCamion != -1) {
                asignacion[mejorCamion] = mejorDeposito;
                costoTotal += costoMinimo;
                
                // 3. REDUCIR el problema: marcamos el camión y el depósito como no disponibles.
                camionAsignado[mejorCamion] = true;
                depositoAsignado[mejorDeposito] = true;
                asignacionesHechas++;
            }
        }
        
        long endTime = System.currentTimeMillis();

        System.out.println("Asignación (Heurística): " + Arrays.toString(asignacion));
        System.out.println("Costo Obtenido: " + costoTotal);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }


    // --- MÉTODOS PARA EL PROBLEMA DEL VIAJANTE (TSP) ---

    public static void resolverTSPFuerzaBruta(int[][] matriz) {
        System.out.println("\nResolviendo TSP con Fuerza Bruta...");
        long startTime = System.currentTimeMillis();

        ArrayList<Integer> depositos = new ArrayList<>();
        // Empezamos la ruta en el depósito 0 y permutamos el resto.
        for (int i = 1; i < NUM_DEPOSITOS; i++) depositos.add(i);

        PermutacionTSP p = new PermutacionTSP();
        p.permutar(depositos, 0, matriz);
        
        long endTime = System.currentTimeMillis();

        System.out.println("Ruta Óptima (Fuerza Bruta): " + p.mejorRutaGlobal);
        System.out.println("Costo Mínimo: " + p.costoMinimoGlobal);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }

    public static void resolverTSPInsercion(int[][] matriz) {
        System.out.println("\nResolviendo TSP con Heurística de Inserción...");
        long startTime = System.currentTimeMillis();

        // Lista de depósitos que aún no han sido visitados.
        List<Integer> noVisitados = new ArrayList<>();
        for (int i = 2; i < NUM_DEPOSITOS; i++) noVisitados.add(i);
        
        // La ruta inicial es 0 -> 1 -> 0.
        List<Integer> ruta = new ArrayList<>();
        ruta.add(0);
        ruta.add(1);

        // Este bucle implementa la idea de Insertion Sort.
        // En cada paso, tomamos un elemento "no ordenado" (no visitado) y lo insertamos
        // en la posición correcta dentro de la sublista "ordenada" (la ruta actual).
        while (!noVisitados.isEmpty()) {
            int depositoAInsertar = noVisitados.remove(0);
            int mejorPosicion = -1;
            int menorCostoExtra = Integer.MAX_VALUE;

            // Buscamos la mejor posición para insertar el nuevo depósito.
            for (int i = 0; i < ruta.size(); i++) {
                int p1 = ruta.get(i);
                // El siguiente punto en la ruta (si es el último, vuelve al inicio).
                int p2 = (i + 1 < ruta.size()) ? ruta.get(i + 1) : ruta.get(0);
                
                // Calculamos el costo de quitar el arco p1->p2 y añadir p1->deposito->p2.
                int costoExtra = matriz[p1][depositoAInsertar] + matriz[depositoAInsertar][p2] - matriz[p1][p2];

                if (costoExtra < menorCostoExtra) {
                    menorCostoExtra = costoExtra;
                    mejorPosicion = i + 1;
                }
            }
            // Insertamos el depósito en su posición correcta (la que minimiza el costo).
            ruta.add(mejorPosicion, depositoAInsertar);
        }

        // Calculamos el costo total de la ruta final.
        int costoTotal = 0;
        for (int i = 0; i < ruta.size(); i++) {
            costoTotal += matriz[ruta.get(i)][ruta.get((i + 1) % ruta.size())];
        }

        long endTime = System.currentTimeMillis();
        
        System.out.println("Ruta (Heurística de Inserción): " + ruta);
        System.out.println("Costo Obtenido: " + costoTotal);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }
    
    // Variables globales para la solución Branch and Bound
    static int costoMinimoGlobalTSP = Integer.MAX_VALUE;
    static List<Integer> mejorRutaGlobalTSP = new ArrayList<>();

    public static void resolverTSPBranchAndBound(int[][] matriz) {
        System.out.println("\nResolviendo TSP con Divide y Vencerás + Branch and Bound...");
        long startTime = System.currentTimeMillis();

        List<Integer> rutaActual = new ArrayList<>();
        rutaActual.add(0); // Empezamos en el depósito 0.
        
        boolean[] visitados = new boolean[NUM_DEPOSITOS];
        visitados[0] = true;
        
        // Llamada inicial a la función recursiva.
        tspRecursivo(matriz, rutaActual, visitados, 0);

        long endTime = System.currentTimeMillis();

        System.out.println("Ruta Óptima (Branch and Bound): " + mejorRutaGlobalTSP);
        System.out.println("Costo Mínimo: " + costoMinimoGlobalTSP);
        System.out.println("Tiempo de ejecución: " + (endTime - startTime) + " ms");
    }

    private static void tspRecursivo(int[][] matriz, List<Integer> rutaActual, boolean[] visitados, int costoActual) {
        // --- BOUND (PODA) ---
        // Si el costo actual ya es peor que la mejor solución encontrada, no seguimos por esta rama.
        // Esto evita explorar caminos inútiles, como se menciona en el práctico.
        if (costoActual >= costoMinimoGlobalTSP) {
            return;
        }

        // --- CASO BASE ---
        // Si la ruta contiene todos los depósitos, hemos completado un camino.
        if (rutaActual.size() == NUM_DEPOSITOS) {
            // Añadimos el costo de volver al inicio.
            int ultimoDeposito = rutaActual.get(rutaActual.size() - 1);
            int costoFinal = costoActual + matriz[ultimoDeposito][0];
            
            // Si esta solución es mejor que la global, la actualizamos.
            if (costoFinal < costoMinimoGlobalTSP) {
                costoMinimoGlobalTSP = costoFinal;
                mejorRutaGlobalTSP = new ArrayList<>(rutaActual);
            }
            return;
        }

        // --- DIVIDE Y VENCERÁS (RECURSIÓN) ---
        // El problema se "divide" explorando cada posible siguiente paso.
        int ultimoDeposito = rutaActual.get(rutaActual.size() - 1);
        for (int i = 0; i < NUM_DEPOSITOS; i++) {
            // Si el depósito 'i' no ha sido visitado...
            if (!visitados[i]) {
                // ...lo añadimos a la ruta.
                visitados[i] = true;
                rutaActual.add(i);
                
                // "Conquistamos" el subproblema más pequeño recursivamente.
                tspRecursivo(matriz, rutaActual, visitados, costoActual + matriz[ultimoDeposito][i]);
                
                // Backtracking: deshacemos el paso para probar otras ramas.
                // Esta es una parte clave de la "Búsqueda Exhaustiva" controlada.
                rutaActual.remove(rutaActual.size() - 1);
                visitados[i] = false;
            }
        }
    }
}


// --- CLASES AUXILIARES PARA GENERAR PERMUTACIONES (FUERZA BRUTA) ---

/**
 * Clase auxiliar para generar permutaciones para el Problema de la Asignación.
 */
class PermutacionAsignacion {
    int[] costoMinimoGlobal = {Integer.MAX_VALUE};
    
    void permutar(ArrayList<Integer> arr, int k, int[][] matriz, int[] mejorAsignacionGlobal, int[] costoMinimo) {
        for (int i = k; i < arr.size(); i++) {
            Collections.swap(arr, i, k);
            permutar(arr, k + 1, matriz, mejorAsignacionGlobal, costoMinimo);
            Collections.swap(arr, k, i);
        }
        if (k == arr.size() - 1) {
            int costoActual = 0;
            for (int j = 0; j < arr.size(); j++) {
                costoActual += matriz[j][arr.get(j)];
            }
            if (costoActual < costoMinimo[0]) {
                costoMinimo[0] = costoActual;
                for (int j = 0; j < arr.size(); j++) {
                     mejorAsignacionGlobal[j] = arr.get(j);
                }
            }
        }
    }
}

/**
 * Clase auxiliar para generar permutaciones para el Problema del Viajante.
 */
class PermutacionTSP {
    int costoMinimoGlobal = Integer.MAX_VALUE;
    List<Integer> mejorRutaGlobal = new ArrayList<>();
    
    void permutar(ArrayList<Integer> arr, int k, int[][] matriz) {
        for (int i = k; i < arr.size(); i++) {
            Collections.swap(arr, i, k);
            permutar(arr, k + 1, matriz);
            Collections.swap(arr, k, i);
        }
        if (k == arr.size() - 1) {
            int costoActual = matriz[0][arr.get(0)];
            for (int j = 0; j < arr.size() - 1; j++) {
                costoActual += matriz[arr.get(j)][arr.get(j + 1)];
            }
            costoActual += matriz[arr.get(arr.size() - 1)][0];

            if (costoActual < costoMinimoGlobal) {
                costoMinimoGlobal = costoActual;
                mejorRutaGlobal = new ArrayList<>();
                mejorRutaGlobal.add(0);
                mejorRutaGlobal.addAll(arr);
            }
        }
    }
}
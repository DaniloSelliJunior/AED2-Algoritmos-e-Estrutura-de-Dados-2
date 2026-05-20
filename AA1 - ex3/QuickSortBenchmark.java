/*
Quicksort é um algoritmo de divisão e conquista que escolhe um pivô,
particiona o vetor e ordena recursivamente as partes.

Complexidade de tempo:
- Caso médio: O(n log n), com divisões equilibradas
- Melhor caso: O(n log n)
- Pior caso: O(n²), quando as divisões são muito desbalanceadas

A estratégia de mediana de três reduz a chance do pior caso,
melhorando o desempenho na prática.

Complexidade de espaço:
- O(log n) no caso médio (recursão)
- O(n) no pior caso
*/

import java.util.Random;

public class QuickSortBenchmark {

    // Pivô último
    public static void quickSortLast(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partitionLast(arr, low, high);
            quickSortLast(arr, low, pi - 1);
            quickSortLast(arr, pi + 1, high);
        }
    }

    private static int partitionLast(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, high);
        return i + 1;
    }

    // Mediana de três
    public static void quickSortMedian(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partitionMedian(arr, low, high);
            quickSortMedian(arr, low, pi - 1);
            quickSortMedian(arr, pi + 1, high);
        }
    }

    private static int partitionMedian(int[] arr, int low, int high) {
        int mid = (low + high) / 2;

        // Ordena low, mid, high
        if (arr[low] > arr[mid]) swap(arr, low, mid);
        if (arr[low] > arr[high]) swap(arr, low, high);
        if (arr[mid] > arr[high]) swap(arr, mid, high);

        // Coloca a mediana como pivô (no final)
        swap(arr, mid, high);

        return partitionLast(arr, low, high);
    }

    // Primitivas
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static int[] gerarVetor(int n) {
        Random rand = new Random();
        int[] arr = new int[n];

        for (int i = 0; i < n; i++) {
            arr[i] = 1000 + rand.nextInt(999999 - 1000 + 1);
        }
        return arr;
    }

    public static int[] copiarVetor(int[] original) {
        return original.clone();
    }

    // Testes
    public static void testar(int n) {
        System.out.println("\nTestando n = " + n);

        int[] original = gerarVetor(n);

        // --- Pivô último ---
        int[] arr1 = copiarVetor(original);
        long inicio1 = System.currentTimeMillis();
        quickSortLast(arr1, 0, arr1.length - 1);
        long fim1 = System.currentTimeMillis();

        System.out.println("QuickSort (pivô último): " + (fim1 - inicio1) + " ms");

        // --- Mediana de três ---
        int[] arr2 = copiarVetor(original);
        long inicio2 = System.currentTimeMillis();
        quickSortMedian(arr2, 0, arr2.length - 1);
        long fim2 = System.currentTimeMillis();

        System.out.println("QuickSort (mediana de três): " + (fim2 - inicio2) + " ms");
    }

    public static void main(String[] args) {
        testar(1_000_000);
        testar(2_000_000);
        testar(3_000_000);
    }
}
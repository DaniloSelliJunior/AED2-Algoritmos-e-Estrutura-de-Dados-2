/*
ANÁLISE DE COMPLEXIDADE DO COUNTING SORT

Problema:
- n = número de votos
- k = número de candidatos (valores de 0 até k-1)

-----------------------------------------------------------
Passos do algoritmo:

1) Inicializar vetor de contagem → O(k)
2) Contar ocorrências dos votos → O(n)
3) Acumular contagens → O(k)
4) Construir vetor ordenado → O(n)

-----------------------------------------------------------
Recorrência (não recursivo):

T(n, k) = O(k) + O(n) + O(k) + O(n)

T(n, k) = O(n + k)

-----------------------------------------------------------
Conclusão:

T(n, k) = O(n + k)


Casos:

Melhor caso:  O(n + k)
Caso médio:   O(n + k)
Pior caso:    O(n + k)

*/

import java.util.Random;

public class CountingSortEleicao {

    public static void main(String[] args) {

        int[] ns = {1000000, 2000000, 3000000};
        int[] ks = {100, 10000, 100000};

        for (int n : ns) {
            for (int k : ks) {

                int[] votos = gerarVotos(n, k);

                long inicio = System.currentTimeMillis();

                int[] ordenado = countingSort(votos, k);

                long fim = System.currentTimeMillis();

                System.out.println("n = " + n + ", k = " + k +
                        " -> Tempo: " + (fim - inicio) + " ms");
            }
        }
    }

    // Gera votos entre 0 e k-1
    public static int[] gerarVotos(int n, int k) {
        Random rand = new Random();
        int[] votos = new int[n];

        for (int i = 0; i < n; i++) {
            votos[i] = rand.nextInt(k);
        }

        return votos;
    }

    // Counting Sort
    public static int[] countingSort(int[] vetor, int k) {

        int n = vetor.length;

        int[] contagem = new int[k];
        int[] saida = new int[n];

        // Conta ocorrências
        for (int i = 0; i < n; i++) {
            contagem[vetor[i]]++;
        }

        // Soma acumulada
        for (int i = 1; i < k; i++) {
            contagem[i] += contagem[i - 1];
        }

        // Monta vetor ordenado (estável)
        for (int i = n - 1; i >= 0; i--) {
            saida[contagem[vetor[i]] - 1] = vetor[i];
            contagem[vetor[i]]--;
        }

        return saida;
    }
}
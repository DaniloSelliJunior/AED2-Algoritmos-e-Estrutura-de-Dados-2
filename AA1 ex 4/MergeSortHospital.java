/*
ANÁLISE DE COMPLEXIDADE DO MERGESORT

Recorrência do algoritmo:

T(n) = 2T(n/2) + O(n)

Explicação:
- O vetor é dividido em 2 partes → 2T(n/2)
- O merge percorre todos os elementos → O(n)

-----------------------------------------------------------
Resolvendo pela expansão (ou Teorema Mestre):

T(n) = 2T(n/2) + n

Expandindo:

= 2[2T(n/4) + n/2] + n
= 4T(n/4) + n + n
= 4T(n/4) + 2n

= 8T(n/8) + 3n
...

Após k níveis:

= 2^k T(n / 2^k) + k*n

Parando quando n / 2^k = 1:

n / 2^k = 1
→ n = 2^k
→ k = log2(n)

Substituindo:

T(n) = n*T(1) + n*log(n)

Como T(1) = constante:

T(n) = O(n log n)

-----------------------------------------------------------
Conclusão:

Melhor caso:  O(n log n)
Caso médio:   O(n log n)
Pior caso:    O(n log n)

-----------------------------------------------------------
*/


import java.util.Random;

public class MergeSortHospital {

    // Função principal
    public static void main(String[] args) {

        int[] tamanhos = {1000000, 2000000, 3000000};

        for (int n : tamanhos) {
            int[] vetor = gerarVetor(n);

            long inicio = System.currentTimeMillis();

            mergeSort(vetor, 0, vetor.length - 1);

            long fim = System.currentTimeMillis();

            System.out.println("n = " + n + " -> Tempo: " + (fim - inicio) + " ms");
        }
    }

    // Gera vetor com valores entre 1000 e 10 milhões
    public static int[] gerarVetor(int n) {
        Random rand = new Random();
        int[] vetor = new int[n];

        for (int i = 0; i < n; i++) {
            vetor[i] = 1000 + rand.nextInt(10000000 - 1000);
        }

        return vetor;
    }

    // Mergesort
    public static void mergeSort(int[] vetor, int inicio, int fim) {
        if (inicio < fim) {
            int meio = (inicio + fim) / 2;

            mergeSort(vetor, inicio, meio);
            mergeSort(vetor, meio + 1, fim);

            merge(vetor, inicio, meio, fim);
        }
    }

    // Função de merge
    public static void merge(int[] vetor, int inicio, int meio, int fim) {

        int n1 = meio - inicio + 1;
        int n2 = fim - meio;

        int[] esquerda = new int[n1];
        int[] direita = new int[n2];

        for (int i = 0; i < n1; i++)
            esquerda[i] = vetor[inicio + i];

        for (int j = 0; j < n2; j++)
            direita[j] = vetor[meio + 1 + j];

        int i = 0, j = 0, k = inicio;

        while (i < n1 && j < n2) {
            if (esquerda[i] <= direita[j]) {
                vetor[k] = esquerda[i];
                i++;
            } else {
                vetor[k] = direita[j];
                j++;
            }
            k++;
        }

        while (i < n1) {
            vetor[k] = esquerda[i];
            i++;
            k++;
        }

        while (j < n2) {
            vetor[k] = direita[j];
            j++;
            k++;
        }
    }
}
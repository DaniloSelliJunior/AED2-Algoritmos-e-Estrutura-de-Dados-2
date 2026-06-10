/*
    Algoritmos e Estruturas de Dados II (AEDs II)
    Atividade: Atividade Avaliativa 2
     
    Descrição: Implementação de uma Árvore AVL para gerenciamento de ranking de um 
               campeonato de e-sports com chaves de score e ID únicos. A estrutura 
               funciona como uma "Order Statistics Tree", onde cada nó armazena o 
               tamanho de sua própria subárvore (campo size). Essa informação é 
               atualizada em tempo constante O(1) durante as rotações, permitindo 
               que as operações de RANK (determinar a posição de um score) e KTH 
               (encontrar o score de uma posição k) sejam resolvidas de forma 
               eficiente navegando apenas pela altura da árvore.
            
    Garante complexidade O(log n) para inserção, remoção e consultas.
    Autor: Danilo Djovano Selli Junior  Nº UFSCAR: 842868
    
    OBS: Foi utilizado o Gemini para auxiliar a validação empírica da estrutura desenvolvida
         (Eu não tive a sacada de utilizar startTime = System.currentTimeMillis() para inserir os competidores), 
         com o intuito de simular uma situação de estresse em um campeonato de grande porte: 
        
         1. Inserção massiva de 2.000.000 de registros com chaves geradas de forma 
            inversamente proporcional ao ID para forçar a atuação das rotações da AVL.
         2. Remoção dos 10% piores colocados (200.000 nós com menores pontuações).
         3. Execução de bateria de 100.000 consultas consecutivas para a operação RANK 
            e mais 100.000 para a operação KTH.
            
         Os tempos de execução foram monitorados via System.currentTimeMillis() para 
         comprovar a eficiência logarítmica do algoritmo na prática.
 */

public class AVLranking {

    // Estrutura do Nó da AVL 
    static class Node {
        int id;
        int score; // Equivalente à chave (key)
        Node left, right;
        int height;
        int size;  // Número de nós na subárvore 

        Node(int id, int score) {
            this.id = id;
            this.score = score;
            this.height = 1;
            this.size = 1;
        }
    }

    private Node root;

    // Métodos utilitários 
    // Função para retornar o height de um nó 
    private int getHeight(Node n) {
        if (n == null)
            return 0;
        else
            return n.height;
    }
    
    // Função para retornar o size de um nó 
    private int getSize(Node n) {
        if (n == null)
            return 0;
        else
            return n.size;
    }

    // Função para retornar o fator de balanço de um nó 
    private int getBalance(Node n) {
        if (n == null)
            return 0;
        else
            return getHeight(n.left) - getHeight(n.right);
    }

    // Atualiza a altura e o tamanho do nó baseado em seus filhos
    private void update(Node n) {
        if (n != null) {
            n.height = 1 + Math.max(getHeight(n.left), getHeight(n.right));
            n.size = 1 + getSize(n.left) + getSize(n.right);
        }
    }

    // Rotações
    
    // Rotação à direita 
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right; 

        // Executa a rotação
        x.right = y;
        y.left = T2;

        // Atualiza as alturas e os tamanhos
        update(y);
        update(x);

        return x; // Nova raiz
    }

    // Rotação à esquerda 
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left; 

        // Executa a rotação
        y.left = x;
        x.right = T2;

        // Atualiza as alturas e os tamanhos
        update(x);
        update(y);

        return y; // Nova raiz
    }

    // Rotação esquerda-direita
    private Node leftRightRotate(Node z) {
        z.left = rotateLeft(z.left);
        return rotateRight(z);
    }

    // Rotação direita-esquerda
    private Node rightLeftRotate(Node z) {
        z.right = rotateRight(z.right);
        return rotateLeft(z);
    }

    // Operações de remoção e inserção

    public void add(int id, int score) {
        root = insert(root, id, score);
    }

    // Inserção
    private Node insert(Node node, int id, int score) {
        if (node == null) {
            return new Node(id, score);
        }

        // Na ida da recursão, caminho TOP-DOWN
        if (score < node.score) { 
            node.left = insert(node.left, id, score);
        } else if (score > node.score) {
            node.right = insert(node.right, id, score);
        } else  
            return node; 
        
        // Caminho BOTTOM-UP iniciando no pai do nó inserido (Na volta da recursão)
        // atualiza as alturas (e também o size para o ranking)
        update(node);

        // calcula o fator de balanço
        int b = getBalance(node);

        // Temos que analisar 4 casos possíveis baseados nos pseudocódicos enviados
        
        // Caso 1: RD (Rotação à Direita)
        if (b > 1 && score < node.left.score) {
            return rotateRight(node);
        }
        // Caso 2: RE (Rotação à Esquerda)
        if (b < -1 && score > node.right.score) {
            return rotateLeft(node);
        }
        // Caso 3: RED (Rotação Esquerda-Direita)
        if (b > 1 && score > node.left.score) {
            return leftRightRotate(node);
        }
        // Caso 4: RDE (Rotação Direita-Esquerda)
        if (b < -1 && score < node.right.score) {
            return rightLeftRotate(node);
        }

        // Se estiver balanceado, retorna o nó sem modificações
        return node;
    }

    public void remove(int score) {
        root = delete(root, score);
    }

    // Remoção baseada fielmente no pseudocódigo AVL_Tree_Delete
    private Node delete(Node rootNode, int score) {
        // Caminho TOP-DOWN para encontrar nó
        if (rootNode == null) return rootNode;

        if (score < rootNode.score) {
            rootNode.left = delete(rootNode.left, score);
        } else if (score > rootNode.score) {
            rootNode.right = delete(rootNode.right, score);
        } else {
            // Se entrar aqui, achou o nó a ser removido!
            if (rootNode.left == null || rootNode.right == null) {
                Node temp = null;
                if (rootNode.left != null)
                    temp = rootNode.left;
                if (rootNode.right != null)
                    temp = rootNode.right;

                // Se nó removido é folha
                if (temp == null) {
                    rootNode = null;
                } else {
                    // Nó a ser removido tem um único filho
                    rootNode = temp;
                }
            } else { // Nó a ser removido possui 2 filhos
                // Encontrar o sucessor (menor da subárvore a direita)
                Node temp = minValueNode(rootNode.right); // Equivalente a Tree_Minimum
                rootNode.id = temp.id;
                rootNode.score = temp.score;
                // Remove o sucessor (sempre terá 1 único filho)
                rootNode.right = delete(rootNode.right, temp.score);
            }
        }

        // Condição de parada da recursão (atingiu NIL)
        if (rootNode == null) return rootNode;

        // Caminho BOTTOM-UP para balanceamento (volta da recursão)
        // Na volta da recursão, atualiza as alturas dos antecessores (e também o size)
        update(rootNode);

        // Fator de balanço dos ancestrais
        int b = getBalance(rootNode);

        // Temos que analisar 4 casos possíveis baseados nas regras do novo pseudocódigo
        
        // Caso 1: RD
        if (b > 1 && getBalance(rootNode.left) >= 0) {
            return rotateRight(rootNode);
        }
        // Caso 2: RED
        if (b > 1 && getBalance(rootNode.left) < 0) {
            return leftRightRotate(rootNode);
        }
        // Caso 3: RE
        if (b < -1 && getBalance(rootNode.right) <= 0) {
            return rotateLeft(rootNode);
        }
        // Caso 4: RDE
        if (b < -1 && getBalance(rootNode.right) > 0) {
            return rightLeftRotate(rootNode);
        }

        // Se estiver balanceado, retorna o nó sem modificações na recursão
        return rootNode;
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }


    // Retorna quantos participantes têm score estritamente MAIOR que x
    public int rank(int x) {
        return getRank(root, x);
    }

    private int getRank(Node node, int x) {
        if (node == null) return 0;

        if (node.score > x) {
            // Se o atual é maior, ele conta + toda a sua subárvore direita (que é maior ainda)
            // e continuamos procurando mais pessoas maiores na subárvore esquerda.
            return 1 + getSize(node.right) + getRank(node.left, x);
        } else {
            // Se o atual é menor ou igual, os maiores só podem estar na subárvore direita.
            return getRank(node.right, x);
        }
    }

    // Retorna o score do k-ésimo colocado (1-indexado, ordem decrescente)
    public int kth(int k) {
        if (k < 1 || k > getSize(root)) return -1; // Fora dos limites
        return getKth(root, k).score;
    }

    private Node getKth(Node node, int k) {
        int rightSize = getSize(node.right);

        // Como queremos ordem decrescente, os melhores estão na direita.
        if (rightSize >= k) {
            return getKth(node.right, k);
        }
        // Se a direita tem exatamente k - 1 elementos, o nó atual é o k-ésimo colocado.
        if (rightSize == k - 1) {
            return node;
        }
        // Caso contrário, ele está na esquerda. Ajustamos k subtraindo os que já pulamos.
        return getKth(node.left, k - (rightSize + 1));
    }

    // Simulação
    public static void main(String[] args) {
        AVLranking ranking = new AVLranking();
        long startTime, endTime;

        System.out.println("--- Iniciando Simulação do Campeonato ---");

        // 1. Inserir 2 milhões de usuários
        startTime = System.currentTimeMillis();
        for (int id = 1; id <= 2000000; id++) {
            int score = 2000000 - id;
            ranking.add(id, score);
        }
        endTime = System.currentTimeMillis();
        System.out.println("1. Inserção de 2M de usuários concluída em: " + (endTime - startTime) + " ms");

        // 2. Remover os 200 mil usuários com menor pontuação (10% piores)
        startTime = System.currentTimeMillis();
        for (int score = 0; score < 200000; score++) {
            ranking.remove(score);
        }
        endTime = System.currentTimeMillis();
        System.out.println("2. Remoção de 200k piores usuários concluída em: " + (endTime - startTime) + " ms");

        // 3. Realizar 100 mil consultas RANK x (x de 900.000 a 999.999)
        startTime = System.currentTimeMillis();
        int rankSumDummy = 0;
        for (int x = 900000; x < 1000000; x++) {
            rankSumDummy += ranking.rank(x);
        }
        endTime = System.currentTimeMillis();
        System.out.println("3. 100 mil consultas RANK executadas em: " + (endTime - startTime) + " ms");

        // 4. Realizar 100 mil consultas KTH k (k de 1 a 100.000)
        startTime = System.currentTimeMillis();
        int kthSumDummy = 0;
        for (int k = 1; k <= 100000; k++) {
            kthSumDummy += ranking.kth(k);
        }
        endTime = System.currentTimeMillis();
        System.out.println("4. 100 mil consultas KTH executadas em: " + (endTime - startTime) + " ms");
    }
}
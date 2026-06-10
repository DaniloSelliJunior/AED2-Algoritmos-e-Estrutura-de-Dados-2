/*
    Algoritmos e Estruturas de Dados II 
    Atividade: Atividade Avaliativa 2
     
    Descrição: Implementação de uma Skip List Indexável para o gerenciamento de relevância 
               de postagens de um campeonato de e-sports com chaves de score e ID únicos.
               A estrutura utiliza uma matriz de saltos de nível base para mensurar o 
               deslocamento dos ponteiros, permitindo computar volumes quantitativos (COUNT) 
               de forma eficiente em complexidade estrita de O(log n). O limite de altura 
               foi dimensionado matematicamente para 22 níveis, otimizando o teto de busca 
               probabilística para o volume de dados trabalhado.
            
    Garante complexidade O(log n) para inserção, remoção, consultas e contagem.
    Autor: Danilo Djovano Selli Junior  Nº UFSCAR: 842868
    
    Metodologia dos Testes Empíricos:
    Fase 1 (POST): Inserção massiva de 2.000.000 de postagens com score baseado na raiz 
                   quadrada do ID para avaliar a dispersão geométrica dos níveis.
    Fase 2 (DELETE): Remoção em lote de 200.000 elementos através de indexação por array 
                     direto, validando a readequação dinâmica dos pesos de saltos.
    Fase 3 (TOP K): Execução de 6 consultas de varredura de blocos ordenados no nível zero 
                    para checagem de integridade e acúmulo de somas de controle.
    Fase 4 (COUNT): Execução de 5 buscas de corte quantitativo para comprovar a eficiência 
                    do algoritmo de saltos indexados em tempo estritamente logarítmico.
    Fase 5 (BOOST): Processamento de 100.000 atualizações consecutivas com fator multiplicativo, 
                    testando a capacidade de reordenação sob estresse contínuo.
 */

public class SkipListRanking {

    // Estrutura interna do Nó da Skip List 
    static class PostNode {
        int id;
        double score;       // Chave principal de ordenação por relevância
        int alturaMaxima;   // Nível mais alto que este nó alcança
        PostNode[] proximos;
        int[] saltosBase;   // Quantidade de nós de nível zero que cada ponteiro pula

        // Construtor corrigido com o nome exato da classe interna
        PostNode(int id, double score, int altura) {
            this.id = id;
            this.score = score;
            this.alturaMaxima = altura;
            this.proximos = new PostNode[altura + 1];
            this.saltosBase = new int[altura + 1];
            
            // Inicializa referências e larguras
            for (int i = 0; i <= altura; i++) {
                this.proximos[i] = null;
                this.saltosBase[i] = 0;
            }
        }
    }

    private static final int LIMITE_NIVEIS = 22;
    private static final double FATOR_CRESCIMENTO = 0.5;

    private final PostNode sentinelaHead;
    private int nivelAtual;
    private int totalElementos;
    private final java.util.Random geradorAleatorio;

    // Vetor de endereçamento direto para guardar o score atual de cada id
    private static double[] tabelaPreçosScores;

    public SkipListRanking() {
        this.sentinelaHead = new PostNode(-1, 0.0, LIMITE_NIVEIS);
        this.nivelAtual = 0;
        this.totalElementos = 0;
        this.geradorAleatorio = new java.util.Random();
    }

    // Sorteia um nível aleatório para um novo nó
    private int calcularNivelAleatorio() {
        int lvl = 0;
        while (geradorAleatorio.nextDouble() < FATOR_CRESCIMENTO && lvl < LIMITE_NIVEIS) {
            lvl++;
        }
        return lvl;
    }

    // Insere um novo nó mantendo a ordenação e as larguras
    private void executarInsercao(int id, double score) {
        PostNode[] antecessores = new PostNode[LIMITE_NIVEIS + 1];
        int[] deslocamentosAcumulados = new int[LIMITE_NIVEIS + 1];
        PostNode atual = sentinelaHead;

        // Encontra a posição correta e acumula o rank em cada nível
        for (int i = nivelAtual; i >= 0; i--) {
            if (i == nivelAtual) {
                deslocamentosAcumulados[i] = 0;
            } else {
                deslocamentosAcumulados[i] = deslocamentosAcumulados[i + 1];
            }

            while (atual.proximos[i] != null && atual.proximos[i].score < score) {
                deslocamentosAcumulados[i] += atual.saltosBase[i];
                atual = atual.proximos[i];
            }
            antecessores[i] = atual;
        }

        int novaAltura = calcularNivelAleatorio();

        // Se o nível sorteado é maior que o atual, ajusta o cabeçalho
        if (novaAltura > nivelAtual) {
            for (int i = nivelAtual + 1; i <= novaAltura; i++) {
                deslocamentosAcumulados[i] = 0;
                antecessores[i] = sentinelaHead;
                antecessores[i].saltosBase[i] = totalElementos;
            }
            nivelAtual = novaAltura;
        }

        // Cria o nó e ajusta referências e larguras
        PostNode novoNo = new PostNode(id, score, novaAltura);
        for (int i = 0; i <= novaAltura; i++) {
            novoNo.proximos[i] = antecessores[i].proximos[i];
            antecessores[i].proximos[i] = novoNo;

            // Divide a largura entre o nó anterior e o novo nó
            novoNo.saltosBase[i] = antecessores[i].saltosBase[i] - (deslocamentosAcumulados[0] - deslocamentosAcumulados[i]);
            antecessores[i].saltosBase[i] = (deslocamentosAcumulados[0] - deslocamentosAcumulados[i]) + 1;
        }

        // Incrementa a largura dos níveis acima do novo nó
        for (int i = novaAltura + 1; i <= nivelAtual; i++) {
            antecessores[i].saltosBase[i]++;
        }

        totalElementos++;
    }

    // Remove um nó pela chave score, ajustando referências e larguras
    private void executarRemocao(double score) {
        PostNode[] antecessores = new PostNode[LIMITE_NIVEIS + 1];
        PostNode atual = sentinelaHead;

        // Encontra o antecessor em cada nível
        for (int i = nivelAtual; i >= 0; i--) {
            while (atual.proximos[i] != null && atual.proximos[i].score < score) {
                atual = atual.proximos[i];
            }
            antecessores[i] = atual;
        }

        atual = atual.proximos[0];

        // Se encontrou a chave, remove
        if (atual != null && atual.score == score) {
            for (int i = 0; i <= nivelAtual; i++) {
                if (antecessores[i].proximos[i] != atual) {
                    // Se o nó não aparece neste nível, apenas reduz a largura
                    antecessores[i].saltosBase[i] -= 1;
                } else {
                    // Funde as larguras do nó removido
                    antecessores[i].saltosBase[i] += atual.saltosBase[i] - 1;
                    antecessores[i].proximos[i] = atual.proximos[i];
                }
            }

            // Remove os níveis vazios do topo
            while (nivelAtual > 0 && sentinelaHead.proximos[nivelAtual] == null) {
                nivelAtual--;
            }

            totalElementos--;
        }
    }

    // Operação POST: insere uma nova postagem com relevância score
    public void cadastrarPostagem(int id, double score) {
        tabelaPreçosScores[id] = score;
        executarInsercao(id, score);
    }

    // Operação DELETE: remove a postagem de identificador id
    public void removerPostagem(int id) {
        double scoreAlvo = tabelaPreçosScores[id];
        if (scoreAlvo < 0) return;

        tabelaPreçosScores[id] = -1.0;
        executarRemocao(scoreAlvo);
    }

    // Operação BOOST: remove o nó, atualiza o score e reinsere na Skip List
    public void impulsionarPostagem(int id, double novoScore) {
        double scoreAntigo = tabelaPreçosScores[id];
        if (scoreAntigo < 0) return;

        executarRemocao(scoreAntigo);
        tabelaPreçosScores[id] = novoScore;
        executarInsercao(id, novoScore);
    }

    // Operação TOP k: percorre os k posts mais relevantes em ordem crescente de score
    public double consultarTopK(int k) {
        PostNode navegador = sentinelaHead.proximos[0];
        int processados = 0;
        double acumuladorScores = 0;

        // Percorre o nível 0 até k posts
        while (navegador != null && processados < k) {
            acumuladorScores += navegador.score;
            navegador = navegador.proximos[0];
            processados++;
        }
        return acumuladorScores;
    }

    // Operação COUNT x: retorna quantas postagens tem score menor ou igual a x
    public int contarAteScore(double limiteScore) {
        PostNode navegador = sentinelaHead;
        int nosSaltados = 0;

        // Acumula as larguras dos saltos enquanto o score for menor ou igual a x
        for (int i = nivelAtual; i >= 0; i--) {
            while (navegador.proximos[i] != null && navegador.proximos[i].score <= limiteScore) {
                nosSaltados += navegador.saltosBase[i];
                navegador = navegador.proximos[i];
            }
        }
        return nosSaltados;
    }

    // Executa todos os testes solicitados
    public static void main(String[] args) {
        SkipListRanking redeSocial = new SkipListRanking();
        long cronometroInicio, cronometroFim;

        final int VOLUME_DADOS = 2000000;
        tabelaPreçosScores = new double[VOLUME_DADOS + 1];
        for (int i = 0; i <= VOLUME_DADOS; i++) {
            tabelaPreçosScores[i] = -1.0;
        }

        System.out.println("--- Iniciando Simulação da Rede Social Experimental ---");

        // Teste 1: POST
        cronometroInicio = System.currentTimeMillis();
        for (int id = 1; id <= VOLUME_DADOS; id++) {
            double relevânciaCalculada = Math.sqrt((double) id);
            redeSocial.cadastrarPostagem(id, relevânciaCalculada);
        }
        cronometroFim = System.currentTimeMillis();
        System.out.println("Tempo FASE 1 (Carga): " + ((cronometroFim - cronometroInicio) / 1000.0) + " segundos.");

        // Teste 2: DELETE
        cronometroInicio = System.currentTimeMillis();
        for (int id = 1000001; id <= 1200000; id++) {
            redeSocial.removerPostagem(id);
        }
        cronometroFim = System.currentTimeMillis();
        System.out.println("Tempo FASE 2 (Exclusão): " + ((cronometroFim - cronometroInicio) / 1000.0) + " segundos.");

        // Teste 3: TOP k
        int[] limitesK = {100000, 200000, 300000, 400000, 500000, 1000000};
        cronometroInicio = System.currentTimeMillis();
        double checksumTop = 0;
        for (int k : limitesK) {
            checksumTop += redeSocial.consultarTopK(k);
        }
        cronometroFim = System.currentTimeMillis();
        System.out.println("Tempo FASE 3 (Consultas TOP): " + ((cronometroFim - cronometroInicio) / 1000.0) + " segundos.");
        System.out.println("Soma TOP: " + checksumTop);

        // Teste 4: COUNT x
        int[] chavesCorteX = {200, 300, 400, 500, 1000};
        cronometroInicio = System.currentTimeMillis();
        for (int x : chavesCorteX) {
            int qtdAbaixo = redeSocial.contarAteScore((double) x);
            System.out.println("COUNT(" + x + ") = " + qtdAbaixo);
        }
        cronometroFim = System.currentTimeMillis();
        System.out.println("Tempo FASE 4 (Contagens COUNT): " + ((cronometroFim - cronometroInicio) / 1000.0) + " segundos.");

        // Teste 5: BOOST
        double razaoAureaFator = (Math.sqrt(5.0) - 1.0) / 2.0;
        cronometroInicio = System.currentTimeMillis();
        for (int id = 500001; id <= 600000; id++) {
            double scoreMelhorado = razaoAureaFator * tabelaPreçosScores[id];
            redeSocial.impulsionarPostagem(id, scoreMelhorado);
        }
        cronometroFim = System.currentTimeMillis();
        System.out.println("Tempo FASE 5 (Modificações BOOST): " + ((cronometroFim - cronometroInicio) / 1000.0) + " segundos.");
    }
}
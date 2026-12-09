// Importa a lista dinâmica usada para acumular combinações antes de criar a matriz.
import java.util.ArrayList;

// Declara a classe responsável por gerar e avaliar as combinações de pesos.
public class AlgoritmoExato {
    // Representa o peso total 1.0 como dez unidades inteiras, cada uma equivalente a 0.1.
    // Usar inteiros na geração evita erros de arredondamento durante as somas.
    private static final int UNIDADES_POR_TOTAL = 10;

    // Ações disponíveis; cada posição corresponde a uma coluna dos vetores de pesos.
    Acoes[] acoes;
    // Vetor auxiliar de pesos; não é usado pela geração atual das combinações.
    double[] pesos;
    // Matriz em que cada linha será uma combinação e cada coluna será o peso de uma ação.
    double[][] combinacoesPesos;
    
    // Cria o algoritmo para trabalhar com as ações recebidas.
    AlgoritmoExato(Acoes[] acoes){
        // Guarda a referência para as ações que serão usadas nas carteiras.
        this.acoes = acoes;
        // Cria um vetor auxiliar com um peso para cada ação.
        this.pesos = new double[acoes.length];
        // Inicializa a matriz sem combinações, mantendo uma coluna por ação.
        this.combinacoesPesos = new double[0][acoes.length];
    }

    // Gera todos os pesos em incrementos de 0.1 e encontra as melhores métricas.
    public void gerarCombinacoesPesos() {
        // Marca o início para medir a geração e a avaliação das carteiras.
        long inicio = System.nanoTime();

        // Sem ações, não existe uma distribuição de pesos que possa somar 1.0.
        if (acoes.length == 0) {
            // Interrompe explicitamente em vez de tentar gerar uma carteira inválida.
            throw new IllegalStateException("Nao e possivel gerar carteiras sem acoes.");
        }

        // Guarda temporariamente cada vetor de pesos gerado pela recursão.
        ArrayList<double[]> combinacoes = new ArrayList<>();
        // Inicia na primeira ação, com todas as dez unidades ainda para distribuir.
        gerarCombinacoesPesos(0, UNIDADES_POR_TOTAL, new int[acoes.length], combinacoes);

        // Converte a lista de vetores em uma matriz bidimensional.
        combinacoesPesos = combinacoes.toArray(new double[0][]);

        // Ainda não há carteira escolhida como melhor para retorno médio.
        Carteira maiorRetornoMedio = null;
        // Ainda não há carteira escolhida como melhor para o índice de Sharpe.
        Carteira maiorSharpeRatio = null;
        // Avalia cada distribuição de pesos que a recursão gerou.
        for (double[] pesosCombinacao : combinacoesPesos) {
            // Cria uma carteira com as ações e os pesos desta combinação.
            Carteira carteira = new Carteira(acoes, pesosCombinacao);
            // Calcula o retorno da carteira em cada um dos 12 meses históricos.
            carteira.calcularRetornosMensais();
            // Calcula a média dos retornos mensais.
            carteira.calcularRetornoMedio();
            // Calcula o desvio padrão, usado como medida de variação dos retornos.
            carteira.calcularDesvioPadrao();
            // Calcula o índice de Sharpe com a média e o desvio padrão obtidos.
            carteira.calcularSharpeRatio();

            // A primeira carteira vira a melhor inicial; depois, só é substituída
            // quando outra carteira apresentar retorno médio maior.
            if (maiorRetornoMedio == null
                || carteira.retornoMedio > maiorRetornoMedio.retornoMedio) {
                // Guarda a carteira que apresentou o maior retorno médio até agora.
                maiorRetornoMedio = carteira;
            }

            // Um Sharpe infinito ou NaN não permite uma comparação válida.
            if (Double.isFinite(carteira.sharpeRatio)
                && (maiorSharpeRatio == null
                    || carteira.sharpeRatio > maiorSharpeRatio.sharpeRatio)) {
                // Guarda a carteira com maior Sharpe finito encontrada até agora.
                maiorSharpeRatio = carteira;
            }
        }

        // Exibe o maior retorno médio entre todas as carteiras avaliadas.
        System.out.println("Maior Retorno Médio: " + maiorRetornoMedio.retornoMedio);
        for (double peso : maiorRetornoMedio.pesos) {
            System.out.print(peso + " ");
        }
        // Informa quando todas as carteiras tiveram Sharpe indefinido ou não finito.
        if (maiorSharpeRatio == null) {
            // Não existe um valor de Sharpe finito para apresentar.
            System.out.println("Maior Sharpe Ratio: nenhuma combinacao com Sharpe finito.");
        } else {
            // Exibe o maior Sharpe finito encontrado.
            System.out.println("Maior Sharpe Ratio: " + maiorSharpeRatio.sharpeRatio);
            for (double peso : maiorSharpeRatio.pesos) {
                System.out.print(peso + " ");
            }
        }

        // Calcula o tempo decorrido em milissegundos após a geração e avaliação.
        double tempoMs = (System.nanoTime() - inicio) / 1_000_000.0;
        System.out.println("Tempo de execucao: " + tempoMs + " ms");
        // Exibe a quantidade total de combinações geradas.
        System.out.println("Tamanho da lista: " + combinacoes.size());
    }

    // Distribui recursivamente as unidades restantes e registra cada distribuição completa.
    private void gerarCombinacoesPesos(
        // Posição da ação que receberá unidades nesta chamada.
        int indice,
        // Quantidade de unidades que ainda precisa ser distribuída.
        int unidadesRestantes,
        // Pesos inteiros já atribuídos às posições das ações.
        int[] pesosEmUnidades,
        // Lista que recebe cada combinação depois de concluída.
        ArrayList<double[]> combinacoes
    ) {
        // Caso-base: a última ação recebe todas as unidades ainda não distribuídas.
        if (indice == acoes.length - 1) {
            // Completa a última posição; assim, a soma total fica sempre em dez unidades.
            pesosEmUnidades[indice] = unidadesRestantes;
            // Cria o vetor de pesos decimais que será guardado como uma combinação.
            double[] combinacao = new double[acoes.length];
            // Converte cada peso inteiro em um valor decimal na escala de 0.1.
            for (int i = 0; i < acoes.length; i++) {
                // A divisão por double produz pesos como 0.0, 0.1, ..., 1.0.
                combinacao[i] = pesosEmUnidades[i] / (double) UNIDADES_POR_TOTAL;
            }
            // Adiciona a combinação completa à lista de resultados.
            combinacoes.add(combinacao);
            // Encerra esta chamada recursiva, pois todas as posições foram preenchidas.
            return;
        }

        // Testa todas as quantidades possíveis para a ação atual, de zero ao restante.
        for (int unidades = 0; unidades <= unidadesRestantes; unidades++) {
            // Registra a quantidade escolhida para a ação desta posição.
            pesosEmUnidades[indice] = unidades;
            // Avança para a próxima ação e desconta as unidades já atribuídas.
            gerarCombinacoesPesos(
                // A próxima posição do vetor de pesos.
                indice + 1,
                // As unidades que ainda podem ser distribuídas.
                unidadesRestantes - unidades,
                // O mesmo vetor, preenchido progressivamente pela recursão.
                pesosEmUnidades,
                // A mesma lista compartilhada por todas as chamadas.
                combinacoes
            );
        }
    }

    // Imprime todas as combinações armazenadas na matriz.
    public void mostrarCombinacoesPesos() {
        // Percorre as linhas; cada linha representa uma carteira candidata.
        for (int i = 0; i < combinacoesPesos.length; i++) {
            // Percorre as colunas da linha; cada coluna é o peso de uma ação.
            for (int j = 0; j < combinacoesPesos[i].length; j++) {
                // Imprime o peso atual seguido de um espaço para separar os valores.
                System.out.print(combinacoesPesos[i][j] + " ");
            }
            // Depois dos pesos de uma carteira, inicia uma nova linha.
            System.out.println();
        }
    }
}

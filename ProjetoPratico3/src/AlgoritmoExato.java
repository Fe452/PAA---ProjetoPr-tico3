import java.util.ArrayList;

public class AlgoritmoExato {
    private static final int UNIDADES_POR_TOTAL = 10;

    Acoes[] acoes;
    double[] pesos;
    double[][] combinacoesPesos;
    
    AlgoritmoExato(Acoes[] acoes){
        this.acoes = acoes;
        this.pesos = new double[acoes.length];
        this.combinacoesPesos = new double[0][acoes.length];
    }

    public void gerarCombinacoesPesos() {
        long inicio = System.nanoTime();

        if (acoes.length == 0) {
            throw new IllegalStateException("Nao e possivel gerar carteiras sem acoes.");
        }

        ArrayList<double[]> combinacoes = new ArrayList<>();
        gerarCombinacoesPesos(0, UNIDADES_POR_TOTAL, new int[acoes.length], combinacoes);

        combinacoesPesos = combinacoes.toArray(new double[0][]);

        Carteira maiorRetornoMedio = null;
        Carteira maiorSharpeRatio = null;
        for (double[] pesosCombinacao : combinacoesPesos) {
            Carteira carteira = new Carteira(acoes, pesosCombinacao);
            carteira.calcularRetornosMensais();
            carteira.calcularRetornoMedio();
            carteira.calcularDesvioPadrao();
            carteira.calcularSharpeRatio();
            carteira.calcularRetornoRealFuturo();

            if (maiorRetornoMedio == null
                || carteira.retornoMedio > maiorRetornoMedio.retornoMedio) {
                maiorRetornoMedio = carteira;
            }

            if (Double.isFinite(carteira.sharpeRatio)
                && (maiorSharpeRatio == null
                    || carteira.sharpeRatio > maiorSharpeRatio.sharpeRatio)) {
                maiorSharpeRatio = carteira;
            }
        }

        System.out.println("Maior Retorno Médio: " + maiorRetornoMedio.retornoMedio);
        System.out.println("Sharpe Ratio da carteira de maior retorno medio: " + maiorRetornoMedio.sharpeRatio);
        System.out.println("Pesos da carteira de maior retorno medio: ");
        for (double peso : maiorRetornoMedio.pesos) {
            System.out.print(peso + " ");
        }
        System.out.println();
        System.out.println("Retorno Real Futuro da carteira de maior retorno medio: " + maiorRetornoMedio.retornoRealFuturo + "\n");
        if (maiorSharpeRatio == null) {
            System.out.println("Maior Sharpe Ratio: nenhuma combinacao com Sharpe finito.");
        } else {
            System.out.println("Retorno Medio da carteira de maior Sharpe Ratio: " + maiorSharpeRatio.retornoMedio);
            System.out.println("Maior Sharpe Ratio: " + maiorSharpeRatio.sharpeRatio);
            System.out.println("Pesos da carteira de maior Sharpe Ratio: ");
            for (double peso : maiorSharpeRatio.pesos) {
                System.out.print(peso + " ");
            }
            System.out.println();
            System.out.println("Retorno Real Futuro da carteira de maior Sharpe Ratio: " + maiorSharpeRatio.retornoRealFuturo);
        }

        double tempoMs = (System.nanoTime() - inicio) / 1_000_000.0;
        System.out.println("Tempo de execucao: " + tempoMs + " ms");
        System.out.println("Tamanho da lista: " + combinacoes.size());
    }

    private void gerarCombinacoesPesos(
        int indice,
        int unidadesRestantes,
        int[] pesosEmUnidades,
        ArrayList<double[]> combinacoes
    ) {
        if (indice == acoes.length - 1) {
            pesosEmUnidades[indice] = unidadesRestantes;
            double[] combinacao = new double[acoes.length];
            for (int i = 0; i < acoes.length; i++) {
                combinacao[i] = pesosEmUnidades[i] / (double) UNIDADES_POR_TOTAL;
            }
            combinacoes.add(combinacao);
            return;
        }

        for (int unidades = 0; unidades <= unidadesRestantes; unidades++) {
            pesosEmUnidades[indice] = unidades;
            gerarCombinacoesPesos(
                indice + 1,
                unidadesRestantes - unidades,
                pesosEmUnidades,
                combinacoes
            );
        }
    }
}

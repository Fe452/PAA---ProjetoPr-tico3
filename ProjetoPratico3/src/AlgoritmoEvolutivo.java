import java.util.ArrayList;

public class AlgoritmoEvolutivo {
    private static final double CHANCE_MINIMA_SOBREVIVENCIA = 0.10;
    private static final double CHANCE_MAXIMA_SOBREVIVENCIA = 0.95;
    private final int tamanhoPopulacao;
    ArrayList<Carteira> populacao = new ArrayList<>();
    ArrayList<Double> chanceDeSobrevivencia = new ArrayList<>();

    public AlgoritmoEvolutivo(Acoes[] acoes, int tamanhoPopulacao) {
        this.tamanhoPopulacao = Math.max(0, tamanhoPopulacao);
        for (int i = 0; i < this.tamanhoPopulacao; i++) {
            Carteira carteira = gerarCarteira(acoes);
            populacao.add(carteira);
        }
    }

    public Carteira gerarCarteira(Acoes[] acoes) {
        Carteira carteira = new Carteira(acoes);
        int quantidadeAcoes = acoes.length;
        int total = 0;
        for (int i = 0; i < quantidadeAcoes; i++) {
            int posicao = (int) (Math.random() * quantidadeAcoes); // Gera uma posição aleatória para a ação
            if(carteira.pesos[posicao] > 0) {
                continue;
            }else carteira.pesos[posicao] = 0; // Inicializa o peso da ação como 0
            int peso = (int) (Math.random() * (10 - total)); // Gera um peso aleatório entre 0 e 9
            carteira.pesos[posicao] = peso / 10.0; // Converte para decimal
            total += peso;
        }
        if(total < 10 && carteira.pesos.length > 0) {
            int posicao = (int) (Math.random() * carteira.pesos.length);
            carteira.pesos[posicao] += (10 - total)/10.0; // Converte para decimal
        }
        return carteira;
    }

    public Carteira gerarCarteira(Carteira carteira1, Carteira carteira2) {
        Carteira novaCarteira = new Carteira(carteira1.acoes);
        int[] pesosEmDecimos = new int[carteira1.pesos.length];
        int total = 0;
        for (int i = 0; i < carteira1.pesos.length; i++) {
            int peso1 = (int) Math.round(carteira1.pesos[i] * 10);
            int peso2 = (int) Math.round(carteira2.pesos[i] * 10);
            if (Math.random() < 0.5 && total + peso1 <= 10) {
                pesosEmDecimos[i] = peso1;
            } else if(total + peso2 <= 10) {
                pesosEmDecimos[i] = peso2;
            }else {
                pesosEmDecimos[i] = 0;
            }
            total += pesosEmDecimos[i];
        }
        if(total < 10 && pesosEmDecimos.length > 0) {
            int posicao = (int) (Math.random() * pesosEmDecimos.length);
            pesosEmDecimos[posicao] += 10 - total;
        }
        for (int i = 0; i < pesosEmDecimos.length; i++) {
            novaCarteira.pesos[i] = pesosEmDecimos[i] / 10.0;
        }
        return novaCarteira;
    }

    public void mutacao(){
        for (int indice = 0; indice < populacao.size(); indice++) {
            Carteira carteira = populacao.get(indice);
            if(Math.random() < 0.1 && carteira.pesos.length > 1) {
                if (Math.random() < 0.2) {
                    populacao.set(indice, gerarCarteira(carteira.acoes));
                    continue;
                }
                int[] pesosEmDecimos = new int[carteira.pesos.length];
                ArrayList<Integer> doadores = new ArrayList<>();
                for (int i = 0; i < carteira.pesos.length; i++) {
                    pesosEmDecimos[i] = (int) Math.round(carteira.pesos[i] * 10);
                    if (pesosEmDecimos[i] > 0) {
                        doadores.add(i);
                    }
                }
                if (!doadores.isEmpty()) {
                    int posicaoDoadora = doadores.get((int) (Math.random() * doadores.size()));
                    int posicaoReceptora = (int) (Math.random() * (carteira.pesos.length - 1));
                    if (posicaoReceptora >= posicaoDoadora) {
                        posicaoReceptora++;
                    }
                    int quantidadeTransferida = 1
                            + (int) (Math.random() * pesosEmDecimos[posicaoDoadora]);
                    pesosEmDecimos[posicaoDoadora] -= quantidadeTransferida;
                    pesosEmDecimos[posicaoReceptora] += quantidadeTransferida;
                    for (int i = 0; i < carteira.pesos.length; i++) {
                        carteira.pesos[i] = pesosEmDecimos[i] / 10.0;
                    }
                }
            }
        }
    }

    public void cruzar(){
        ArrayList<Carteira> novasCarteiras = new ArrayList<>();
        for (Carteira carteira : populacao) {
            if(Math.random() < chanceDeSobrevivencia.get(populacao.indexOf(carteira))) { // 5% de chance de cruzamento
                Carteira carteira2 = populacao.get((int) (Math.random() * populacao.size())); // Seleciona uma carteira aleatória da população
                Carteira carteira3 = gerarCarteira(carteira, carteira2);
                novasCarteiras.add(carteira3);
            }
        }
        populacao.addAll(novasCarteiras);
    }

    public void calcularChanceDeSobrevivenciaSharpe() {
        double[] pontuacoes = new double[populacao.size()];
        int i = 0;
        for(Carteira carteira : populacao) {
            carteira.calcularRetornosMensais();
            carteira.calcularRetornoMedio();
            carteira.calcularDesvioPadrao();
            carteira.calcularSharpeRatio();
            pontuacoes[i++] = carteira.sharpeRatio;
        }
        calcularChancesDeSobrevivencia(pontuacoes);
    }

    public void calcularChanceDeSobrevivenciaRetorno() {
        double[] pontuacoes = new double[populacao.size()];
        int i = 0;
        for(Carteira carteira : populacao) {
            carteira.calcularRetornosMensais();
            carteira.calcularRetornoMedio();
            pontuacoes[i++] = carteira.retornoMedio;
        }
        calcularChancesDeSobrevivencia(pontuacoes);
    }

    private void calcularChancesDeSobrevivencia(double[] pontuacoes) {
        chanceDeSobrevivencia.clear();
        ArrayList<Integer> indicesOrdenados = new ArrayList<>();
        for (int i = 0; i < pontuacoes.length; i++) {
            chanceDeSobrevivencia.add(0.0);
            indicesOrdenados.add(i);
        }
        indicesOrdenados.sort((i, j) -> Double.compare(
                pontuacaoOrdenavel(pontuacoes[j]),
                pontuacaoOrdenavel(pontuacoes[i])));

        int inicioGrupo = 0;
        while (inicioGrupo < indicesOrdenados.size()) {
            double pontuacao = pontuacaoOrdenavel(pontuacoes[indicesOrdenados.get(inicioGrupo)]);
            int fimGrupo = inicioGrupo;
            while (fimGrupo + 1 < indicesOrdenados.size()
                    && Double.compare(pontuacaoOrdenavel(
                            pontuacoes[indicesOrdenados.get(fimGrupo + 1)]), pontuacao) == 0) {
                fimGrupo++;
            }

            double posicaoMedia = (inicioGrupo + fimGrupo) / 2.0;
            double chance = indicesOrdenados.size() == 1
                    ? CHANCE_MAXIMA_SOBREVIVENCIA
                    : CHANCE_MAXIMA_SOBREVIVENCIA
                            - posicaoMedia * (CHANCE_MAXIMA_SOBREVIVENCIA
                                    - CHANCE_MINIMA_SOBREVIVENCIA)
                                    / (indicesOrdenados.size() - 1);
            chance = Math.max(CHANCE_MINIMA_SOBREVIVENCIA,
                    Math.min(CHANCE_MAXIMA_SOBREVIVENCIA, chance));
            for (int i = inicioGrupo; i <= fimGrupo; i++) {
                chanceDeSobrevivencia.set(indicesOrdenados.get(i), chance);
            }
            inicioGrupo = fimGrupo + 1;
        }
    }

    private double pontuacaoOrdenavel(double pontuacao) {
        return Double.isNaN(pontuacao) ? Double.NEGATIVE_INFINITY : pontuacao;
    }

    public void reduzirPopulacao() {
        ArrayList<Carteira> candidatas = new ArrayList<>(populacao);
        ArrayList<Double> chances = new ArrayList<>(chanceDeSobrevivencia);
        ArrayList<Carteira> novaPopulacao = new ArrayList<>();
        int melhorIndice = 0;
        for (int i = 0; i < candidatas.size(); i++) {
            if (chances.get(i) > chances.get(melhorIndice)) {
                melhorIndice = i;
            }
            if (Math.random() < chances.get(i)) {
                novaPopulacao.add(candidatas.get(i));
            }
        }
        Carteira melhorCarteira = candidatas.isEmpty() ? null : candidatas.get(melhorIndice);
        if (tamanhoPopulacao > 0 && melhorCarteira != null && !novaPopulacao.contains(melhorCarteira)) {
            novaPopulacao.add(melhorCarteira);
        }
        while (novaPopulacao.size() > tamanhoPopulacao) {
            int indice = (int) (Math.random() * novaPopulacao.size());
            if (novaPopulacao.get(indice) == melhorCarteira) {
                indice = (indice + 1) % novaPopulacao.size();
            }
            novaPopulacao.remove(indice);
        }
        while (novaPopulacao.size() < tamanhoPopulacao && !candidatas.isEmpty()) {
            Carteira carteira1 = candidatas.get((int) (Math.random() * candidatas.size()));
            Carteira carteira2 = candidatas.get((int) (Math.random() * candidatas.size()));
            novaPopulacao.add(gerarCarteira(carteira1, carteira2));
        }
        int quantidadeImigrantes = Math.min(
                Math.max(1, tamanhoPopulacao / 10),
                Math.max(0, novaPopulacao.size() - 1));
        for (int i = 0; i < quantidadeImigrantes; i++) {
            int posicao;
            do {
                posicao = (int) (Math.random() * novaPopulacao.size());
            } while (novaPopulacao.get(posicao) == melhorCarteira);
            novaPopulacao.set(posicao, gerarCarteira(melhorCarteira.acoes));
        }
        populacao = novaPopulacao;
        chanceDeSobrevivencia.clear();
    }

    public void mostrarPopulacao() {
        for (Carteira carteira : populacao) {
            System.out.print("Pesos: ");
            for (double peso : carteira.pesos) {
                System.out.print(peso + " ");
            }
            System.out.println();
        }
    }

    public void mostrarChanceDeSobrevivencia() {
        for (double chance : chanceDeSobrevivencia) {
            System.out.println(chance);
        }
    }

    public void mostrarMelhorCarteiraSharpe() {
        Carteira melhorCarteira = null;
        for (Carteira carteira : populacao) {
            if (melhorCarteira == null || carteira.sharpeRatio > melhorCarteira.sharpeRatio) {
                melhorCarteira = carteira;
            }
        }
        System.out.print("Melhor Carteira: ");
        for (double peso : melhorCarteira.pesos) {
            System.out.print(peso + " ");
        }
        System.out.println("Sharpe Ratio: " + melhorCarteira.sharpeRatio);
        System.out.println();
    }

    public void mostrarMelhorCarteiraRetorno() {
        Carteira melhorCarteira = null;
        for (Carteira carteira : populacao) {
            if (melhorCarteira == null || carteira.retornoMedio > melhorCarteira.retornoMedio) {
                melhorCarteira = carteira;
            }
        }
        System.out.print("Melhor Carteira: ");
        for (double peso : melhorCarteira.pesos) {
            System.out.print(peso + " ");
        }
        System.out.println("Retorno Medio: " + melhorCarteira.retornoMedio);
        System.out.println();
    }

    public void executarAlgoritmo(int numeroGeracoes, int tipoDeAnalise) {
        for (int i = 0; i < numeroGeracoes; i++) {
            mutacao();
            if(tipoDeAnalise == 1) {
                calcularChanceDeSobrevivenciaSharpe();
            } else {
                calcularChanceDeSobrevivenciaRetorno();
            }
            cruzar();
            if(tipoDeAnalise == 1) {
                calcularChanceDeSobrevivenciaSharpe();
            } else {
                calcularChanceDeSobrevivenciaRetorno();
            }
            reduzirPopulacao();
        }
        mostrarPopulacao();
        mostrarChanceDeSobrevivencia();
        if (tipoDeAnalise == 1) {
            calcularChanceDeSobrevivenciaSharpe();
            mostrarMelhorCarteiraSharpe();
        } else {
            calcularChanceDeSobrevivenciaRetorno();
            mostrarMelhorCarteiraRetorno();
        }
    }
}

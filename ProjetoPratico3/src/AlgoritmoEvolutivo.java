import java.util.ArrayList;

public class AlgoritmoEvolutivo {
   ArrayList<Carteira> populacao;
   ArrayList<Double> chance =new ArrayList<>();
    int tamanhoPopulacao;

   AlgoritmoEvolutivo(Acoes[] acoes, int tamanhoPopulacao){
        populacao = new ArrayList<>();
        this.tamanhoPopulacao = tamanhoPopulacao;
        for (int i = 0; i < tamanhoPopulacao; i++) {
            
            Carteira carteira = gerarPopulacao(acoes);
            populacao.add(carteira);
            chance.add(1.0);
        }
    }

    public Carteira gerarPopulacao(Acoes[] acoes){
        double[] pesosAleatorios = new double[acoes.length];
        for (int j = 0; j < acoes.length; j++) {
            pesosAleatorios[j] = (int) (Math.random() * 11) / 10.0;
        }
        normalizarPesos(pesosAleatorios);
        return new Carteira(acoes, pesosAleatorios);
    }

    private void normalizarPesos(double[] pesos) {
        if (pesos.length == 0) return;
        double soma = 0.0;
        for (double peso : pesos) soma += Math.max(0.0, peso);
        int total = 0;
        for (int i = 0; i < pesos.length; i++) {
            pesos[i] = soma == 0.0 ? 0 : Math.floor(Math.max(0.0, pesos[i]) / soma * 10);
            total += (int) pesos[i];
        }
        while (total < 10) { pesos[(int) (Math.random() * pesos.length)]++; total++; }
        while (total > 10) { int i = (int) (Math.random() * pesos.length); if (pesos[i] > 0) { pesos[i]--; total--; } }
        for (int i = 0; i < pesos.length; i++) pesos[i] /= 10.0;
    }

    public void mutacao(){
        for (Carteira carteira : populacao) {
            if(Math.random() > 0.5) continue; // 50% de chance de mutação
            double[] pesos = carteira.pesos;
            int index = (int) (Math.random() * pesos.length);
            double mutacao = (Math.random() * 0.2) - 0.1; // Gera um valor de mutação entre -0.1 e 0.1
            pesos[index] += mutacao;
            if (pesos[index] < 0) {
                pesos[index] = 0;
            }
            normalizarPesos(pesos);
        }
    }

    public void reproducao(){
        ArrayList<Carteira> pais = new ArrayList<>(populacao);
        ArrayList<Double> chancesPais = new ArrayList<>(chance);
        for (int i = 0; i < tamanhoPopulacao/2 && !pais.isEmpty(); i++) {
            Carteira carteira1 = pais.get(selecionarIndiceRoleta(chancesPais));
            Carteira carteira2 = pais.get(selecionarIndiceRoleta(chancesPais));
            double[] pesos1 = carteira1.pesos.clone();
            double[] pesos2 = carteira2.pesos.clone();
            if (pesos1.length == 0) continue;
            int pontoCorte = (int) (Math.random() * pesos1.length);
            Carteira novaCarteira1 = new Carteira(carteira1.acoes);
            Carteira novaCarteira2 = new Carteira(carteira2.acoes);
            novaCarteira1.pesos = pesos1;
            novaCarteira2.pesos = pesos2;
            for (int j = pontoCorte; j < pesos1.length; j++) {
                double temp = novaCarteira1.pesos[j];
                novaCarteira1.pesos[j] = novaCarteira2.pesos[j];
                novaCarteira2.pesos[j] = temp;
            }
            normalizarPesos(novaCarteira1.pesos);
            normalizarPesos(novaCarteira2.pesos);
            populacao.add(novaCarteira1);
            chance.add(0.0);
            populacao.add(novaCarteira2);
            chance.add(0.0);
        }
    }

    public void analisarPopulacao(){
        for (Carteira carteira : populacao) {
            carteira.calcularRetornosMensais();
            carteira.calcularRetornoMedio();
            carteira.calcularDesvioPadrao();
            carteira.calcularSharpeRatio();
            carteira.calcularRetornoRealFuturo();
        }
    }

    public void atualizarChance(String tipo){
        if (!tipo.equals("sharpe") && !tipo.equals("retorno")) {
            throw new IllegalArgumentException("Tipo de analise invalido: " + tipo);
        }
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < populacao.size(); i++) indices.add(i);
        indices.sort((i, j) -> Double.compare(
                pontuacao(populacao.get(j), tipo), pontuacao(populacao.get(i), tipo)));

        chance.clear();
        for (int i = 0; i < populacao.size(); i++) chance.add(0.0);
        double somaPesos = populacao.size() * (populacao.size() + 1.0) / 2.0;
        int inicioGrupo = 0;
        while (inicioGrupo < indices.size()) {
            int fimGrupo = inicioGrupo;
            double valor = pontuacao(populacao.get(indices.get(inicioGrupo)), tipo);
            while (fimGrupo + 1 < indices.size()
                    && Double.compare(valor, pontuacao(
                            populacao.get(indices.get(fimGrupo + 1)), tipo)) == 0) {
                fimGrupo++;
            }
            double pesoMedio = populacao.size() - (inicioGrupo + fimGrupo) / 2.0;
            double probabilidade = pesoMedio / somaPesos;
            for (int i = inicioGrupo; i <= fimGrupo; i++) {
                chance.set(indices.get(i), probabilidade);
            }
            inicioGrupo = fimGrupo + 1;
        }
    }

    private double pontuacao(Carteira carteira, String tipo) {
        double valor = tipo.equals("sharpe") ? carteira.sharpeRatio : carteira.retornoMedio;
        return Double.isNaN(valor) ? Double.NEGATIVE_INFINITY : valor;
    }

    private int selecionarIndiceRoleta(ArrayList<Double> chances) {
        double soma = 0.0;
        for (double valor : chances) {
            if (Double.isFinite(valor) && valor > 0.0) soma += valor;
        }
        if (soma == 0.0) return (int) (Math.random() * chances.size());
        double sorteio = Math.random() * soma;
        for (int i = 0; i < chances.size(); i++) {
            double valor = chances.get(i);
            if (Double.isFinite(valor) && valor > 0.0) {
                sorteio -= valor;
                if (sorteio < 0.0) return i;
            }
        }
        return chances.size() - 1;
    }

    public void reduzirPopulacao(){
        ArrayList<Carteira> candidatas = new ArrayList<>(populacao);
        ArrayList<Double> chancesCandidatas = new ArrayList<>(chance);
        ArrayList<Carteira> sobreviventes = new ArrayList<>();
        int quantidadeSobreviventes = Math.min(tamanhoPopulacao, candidatas.size());
        while (sobreviventes.size() < quantidadeSobreviventes) {
            int indice = selecionarIndiceRoleta(chancesCandidatas);
            sobreviventes.add(candidatas.remove(indice));
            chancesCandidatas.remove(indice);
        }
        populacao = sobreviventes;
        chance.clear();
    }

    public void encontrarMelhorCarteira(String tipo){
        Carteira melhorCarteira = populacao.get(0);
        for (Carteira carteira : populacao) {
            if(tipo.equals("sharpe")){
                if(carteira.sharpeRatio > melhorCarteira.sharpeRatio){
                    melhorCarteira = carteira;
                }
            } else if (tipo.equals("retorno")){
                if(carteira.retornoMedio > melhorCarteira.retornoMedio){
                    melhorCarteira = carteira;
                }
            }
        }
        System.out.println("Melhor Carteira:");
        System.out.println("Pesos: ");
        for (double peso : melhorCarteira.pesos) {
            System.out.print(peso + " ");
        }
        System.out.println("Retorno Medio: " + melhorCarteira.retornoMedio);
        System.out.println("Sharpe Ratio: " + melhorCarteira.sharpeRatio);
        System.out.println("Retorno Real Futuro: " + melhorCarteira.retornoRealFuturo);
    }

    public void executarAlgoritmo(int geracoes, int tipo){
        for (int i = 0; i < geracoes; i++) {
            mutacao();
            analisarPopulacao();
            if(tipo == 1){
                atualizarChance("sharpe");
            } else if (tipo == 2){
                atualizarChance("retorno");
            }
            reproducao();
            analisarPopulacao();
            if(tipo == 1){
                atualizarChance("sharpe");
            } else if (tipo == 2){
                atualizarChance("retorno");
            }
            reduzirPopulacao();
        }
        if(tipo == 1){
            analisarPopulacao();
            encontrarMelhorCarteira("sharpe");
        } else if (tipo == 2){
            analisarPopulacao();
            encontrarMelhorCarteira("retorno");
        }
    }

}

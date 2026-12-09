public class Carteira {
    Acoes[] acoes;
    double[] pesos;
    double[] retornosMensais;
    double retornoMedio;
    double desvioPadrao;
    double sharpeRatio;
    double retornoRealFuturo;

    Carteira(Acoes[] acoes){
        this.acoes = acoes;
        this.pesos = new double[acoes.length];
    }

    Carteira(Acoes[] acoes, double[] pesos){
        this.acoes = acoes;
        this.pesos = pesos;
    }

    public void setPesos(double[] pesos) {
        this.pesos = pesos;
    }

    public void calcularRetornosMensais() {
        retornosMensais = new double[12];
        for (int i = 0; i < 12; i++) {
            double retornoMensal = 0.0;
            for (int j = 0; j < acoes.length; j++) {
                retornoMensal += acoes[j].retornosPassados[i] * pesos[j];
            }
            retornosMensais[i] = retornoMensal;
        }
    }

    public void calcularRetornoMedio() {
        double retornoMedio = 0.0;
        for (int i = 0; i < 12; i++) {
            retornoMedio += retornosMensais[i];
        }
        this.retornoMedio = retornoMedio/12;
    }

    public void calcularDesvioPadrao() {
        double somaQuadrados = 0.0;
        for (int i = 0; i < 12; i++) {
            somaQuadrados += Math.pow(retornosMensais[i] - retornoMedio, 2);
        }
        this.desvioPadrao = Math.sqrt(somaQuadrados / 12);
    }

    public void calcularSharpeRatio() {
        this.sharpeRatio = retornoMedio / desvioPadrao;
    }

    public void calcularRetornoRealFuturo() {
        double retornoRealFuturo = 0.0;
        for (int i = 0; i < acoes.length; i++) {
            retornoRealFuturo += acoes[i].retornoFuturo * pesos[i];
        }
        this.retornoRealFuturo = retornoRealFuturo;
    }
}

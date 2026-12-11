public class ValidarSelecaoTmp {
    public static void main(String[] args) {
        Acoes[] acoes = new Acoes[3];
        for (int i = 0; i < acoes.length; i++) {
            double[] retornos = new double[12];
            for (int j = 0; j < retornos.length; j++) retornos[j] = (i + 1) * 0.01 + j * 0.001;
            acoes[i] = new Acoes("A" + i, retornos, 0.01);
        }
        AlgoritmoEvolutivo algoritmo = new AlgoritmoEvolutivo(acoes, 20);
        for (String tipo : new String[] { "retorno", "sharpe" }) {
            algoritmo.analisarPopulacao();
            algoritmo.atualizarChance(tipo);
            double soma = 0.0;
            for (double p : algoritmo.chance) soma += p;
            if (Math.abs(soma - 1.0) > 1e-9) throw new AssertionError("Roleta não normalizada: " + soma);
            algoritmo.reproducao();
            if (algoritmo.populacao.size() != 40) throw new AssertionError("Filhos não gerados corretamente");
            algoritmo.analisarPopulacao();
            algoritmo.atualizarChance(tipo);
            algoritmo.reduzirPopulacao();
            if (algoritmo.populacao.size() != 20 || !algoritmo.chance.isEmpty())
                throw new AssertionError("Redução deixou estado inconsistente");
            for (Carteira c : algoritmo.populacao) {
                double total = 0.0;
                for (double peso : c.pesos) total += peso;
                if (Math.abs(total - 1.0) > 1e-9) throw new AssertionError("Pesos inválidos: " + total);
            }
        }
        System.out.println("Seleção e reprodução validadas.");
    }
}

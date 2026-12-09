import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class LeitorTxt {
    public static Acoes[] lerAcoes(String caminho) throws FileNotFoundException {
        try (Scanner scanner = new Scanner(new File(caminho), "UTF-8")) {
            if (!scanner.hasNextInt()) {
                throw new IllegalArgumentException("O arquivo deve comecar com a quantidade de acoes.");
            }

            int quantidadeAcoes = scanner.nextInt();
            if (quantidadeAcoes <= 0) {
                throw new IllegalArgumentException("A quantidade de acoes deve ser maior que zero.");
            }

            Acoes[] acoes = new Acoes[quantidadeAcoes];
            for (int i = 0; i < quantidadeAcoes; i++) {
                if (!scanner.hasNext()) {
                    throw new IllegalArgumentException("Faltou o nome da acao " + (i + 1) + ".");
                }

                String nome = scanner.next();
                double[] retornosPassados = new double[12];
                for (int j = 0; j < retornosPassados.length; j++) {
                    retornosPassados[j] = lerDouble(scanner, "retorno " + (j + 1) + " da acao " + nome);
                }

                double retornoFuturo = lerDouble(scanner, "retorno futuro da acao " + nome);
                acoes[i] = new Acoes(nome, retornosPassados, retornoFuturo);
            }

            if (scanner.hasNext()) {
                throw new IllegalArgumentException("O arquivo contem dados extras apos as acoes informadas.");
            }

            return acoes;
        }
    }

    private static double lerDouble(Scanner scanner, String campo) {
        if (!scanner.hasNext()) {
            throw new IllegalArgumentException("Arquivo incompleto: faltou " + campo + ".");
        }

        String valor = scanner.next();
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor invalido para " + campo + ": " + valor, e);
        }
    }
}

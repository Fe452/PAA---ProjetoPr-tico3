import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine(); // Consume the newline character after the integer input
        Acoes[] acoes = new Acoes[n];
        for(int i = 0; i < n; i++) {
            String input = new String();
            input = scanner.next();
            double[] retornosPassados = new double[12];
            for(int j = 0; j < input.length(); j++) {
                retornosPassados[j] = scanner.nextDouble();
            }
            double retornoFuturo = scanner.nextDouble();
            acoes[i] = new Acoes(input, retornosPassados, retornoFuturo);
        }
        
        scanner.close();
    }
}

public class App {
        public static void main(String[] args) throws Exception {
            Acoes[] acoes = LeitorTxt.lerAcoes("src\\teste.txt");
            
            AlgoritmoExato algoritmo = new AlgoritmoExato(acoes);
            algoritmo.gerarCombinacoesPesos();

            AlgoritmoEvolutivo algoritmoEvolutivo = new AlgoritmoEvolutivo(acoes, 100);
            algoritmoEvolutivo.executarAlgoritmo(300, 2);
            algoritmoEvolutivo = new AlgoritmoEvolutivo(acoes, 100);  
            algoritmoEvolutivo.executarAlgoritmo(300, 1);   
    }
}

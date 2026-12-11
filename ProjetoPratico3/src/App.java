public class App {
        public static void main(String[] args) throws Exception {
        Acoes[] acoes = LeitorTxt.lerAcoes("src\\teste.txt");
        AlgoritmoExato algoritmo = new AlgoritmoExato(acoes);
        
        algoritmo.gerarCombinacoesPesos();
        AlgoritmoEvolutivo algoritmoEvolutivo = new AlgoritmoEvolutivo(acoes, 1000);
        algoritmoEvolutivo.executarAlgoritmo(1000, 2);
        algoritmoEvolutivo = new AlgoritmoEvolutivo(acoes, 1000);  
        algoritmoEvolutivo.executarAlgoritmo(1000, 1);   
    }
}

/**
 * Classe principal que inicia a aplicacao do Jogo da Forca.
 * Contem apenas o metodo main que cria uma instancia do controlador
 * e inicia a execucao do programa.
 * 
 * @author Kelly Piacheski de Abreu Wolmer
 * @version 1.0
 */
public class Main {
    
    /**
     * Metodo principal que inicia a aplicacao.
     * Cria uma instancia de ExecutaJogo e chama o metodo executar().
     * 
     * @param args Argumentos da linha de comando (nao utilizados)
     */
    public static void main(String[] args) {
        ExecutaJogo executaJogo = new ExecutaJogo();
        executaJogo.executar();
    }
}

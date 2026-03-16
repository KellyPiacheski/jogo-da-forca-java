/**
 * Interface que define os metodos para gestao de palavras.
 * Define o contrato que qualquer gestor de palavras deve cumprir.
 */

public interface GestorPalavrasInterface {
    boolean carregarPalavras();
    String escolherPalavraAleatoria() ;
    int obterTotalPalavras() ;
    boolean validarFicheiro();
}

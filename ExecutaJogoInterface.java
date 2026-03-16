/**
 * Interface que define os metodos do controlador principal.
 * Define o contrato para classes que gerenciam a execução do jogo.
 */

public interface ExecutaJogoInterface {

    void executar();
    void iniciar();
    void mostrarMenuPrincipal();
    void processarOpcao(int opcao);
    void executarJogo();
    void mostrarEstatisticas();
    boolean validarEntrada(String entrada) ;
}

import java.io.File;
import java.util.Scanner;

/**
 * Classe controladora principal da aplicacao.
 * Gere o fluxo do programa, menu principal e interação com o utilizador.
 * 
 * @author Kelly Piacheski de Abreu Wolmer
 * @version 1.0
 */
public class ExecutaJogo implements ExecutaJogoInterface {
    
    /** Scanner para leitura de entrada do utilizador */
    private Scanner scanner;
    
    /** Instancia do jogo da forca */
    private JogoForca jogoForca;
    
    /** Gestor de palavras */
    private GestorPalavras gestorPalavras;
    
    /** Controlo do loop principal do programa */
    private boolean continuar;
    
    /**
     * Construtor da classe ExecutaJogo.
     * Inicializa o scanner, obtem instancia Singleton do gestor de palavras e cria jogo da forca.
     * 
     * DESIGN PATTERN USADO: Singleton
     * - GestorPalavras.obterInstancia() garante uma unica instancia
     * - Palavras sao carregadas apenas uma vez durante toda a execucao
     */
    public ExecutaJogo() {
        this.scanner = new Scanner(System.in);
        this.gestorPalavras = GestorPalavras.obterInstancia("palavras.txt");
        this.jogoForca = new JogoForca(gestorPalavras);
        this.continuar = true;
    }
    
    @Override
    public void executar() {
        iniciar();
        
        while (continuar) {
            mostrarMenuPrincipal();
            
            String entrada = scanner.nextLine();
            
            if (validarEntrada(entrada)) {
                int opcao = Integer.parseInt(entrada);
                processarOpcao(opcao);
            } else {
                System.out.println("\nOpção inválida! Digite apenas 1, 2 ou 3.");
            }
        }

        scanner.close();
    }
    
    @Override
    public void iniciar() {
        System.out.println("=== JOGO DA FORCA ===");
        System.out.println("Bem-vindo ao Jogo da Forca!");
        System.out.println("\nCarregando palavras do ficheiro...");
        
        if (!gestorPalavras.validarFicheiro()) {
            System.out.println("ERRO: Ficheiro 'palavras.txt' não encontrado!");
            System.out.println("Verifique se o ficheiro existe no diretório do projeto.");
            continuar = false;
            return;
        }
        
        if (gestorPalavras.carregarPalavras()) {
            System.out.println("Sistema inicializado!");
            System.out.println("Total de palavras disponíveis: " + gestorPalavras.obterTotalPalavras() + "\n");
        } else {
            continuar = false;
        }
    }
    
    @Override
    public void mostrarMenuPrincipal() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("=== MENU PRINCIPAL ===");
        System.out.println("=".repeat(40));
        System.out.println("1. Novo Jogo");
        System.out.println("2. Ver Estatísticas");
        System.out.println("3. Sair");
        System.out.println("=".repeat(40));
        System.out.print("Escolha uma opção: ");
    }
    
    @Override
    public void processarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                executarJogo();
                break;
            case 2:
                mostrarEstatisticas();
                break;
            case 3:
                mostrarDespedida();
                continuar = false;
                break;
            default:
                System.out.println("\nOpção inválida! Escolha 1, 2 ou 3.");
        }
    }
    
    @Override
    public void executarJogo() {
        if (!jogoForca.inicializarJogo()) {
            System.out.println("ERRO ao inicializar o jogo!");
            return;
        }
        
        if (jogoForca.isFirstGame()) {
            jogoForca.mostrarEstado();
        } else {
            jogoForca.mostrarEstadoInicial();
        }
        jogoForca.mostrarForca();
        
        while (!jogoForca.isJogoTerminado()) {
            char letra = lerLetra();
            if (letra == '\0') {  // Se lerLetra() retornou '\0' (entrada inválida), volta para o while
                continue;
            }
            
            jogoForca.processarTentativa(letra);
        }
        
        imprimirCabecalho("JOGO TERMINADO");
        
        String resposta = perguntarJogarNovamente();
        
        if (resposta.equals("S") || resposta.equals("SIM")) {
            System.out.println("Iniciando novo jogo...");
            executarJogo();
        }
    }
    
    private String perguntarJogarNovamente() {
        while (true) {
            System.out.print("Deseja jogar novamente? (S/N): ");
            String resposta = scanner.nextLine().trim().toUpperCase();
            
            if (resposta.equals("S") || resposta.equals("SIM")) {
                return resposta;
            }
            
            if (resposta.equals("N") || resposta.equals("NAO") || resposta.equals("NÃO")) {
                return "N";
            }
            
            System.out.println("Resposta invalida! Digite S (Sim) ou N (Nao).");
        }
    }
    
    @Override
    public void mostrarEstatisticas() {
        imprimirCabecalho("ESTATISTICAS DOS JOGOS");

        File ficheiro = new File("Estatisticas_Jogo/estatisticas.txt");

        System.out.println("Lendo ficheiro estatisticas.txt...");
        
        if (!ficheiro.exists() || ficheiro.length() == 0) {
            System.out.println("\nAinda não existem estatísticas!");
            System.out.println("Jogue alguns jogos primeiro.");
            return;
        }
        
        try (Scanner leitor = new Scanner(ficheiro, "UTF-8")) {
            System.out.println("\nHISTÓRICO DE JOGOS:");
            // Contadores para estatísticas
            int contador = 1; // Número da linha exibida
            int vitorias = 0; // Total de vitórias
            int derrotas = 0; // Total de derrotas
            
            while (leitor.hasNextLine()) {
                String linha = leitor.nextLine().trim();
                
                if (linha.isEmpty()) {
                    continue;
                }
                
                String[] partes = linha.split(",");
                
                if (partes.length != 3) { // Se não tiver exatamente 3 partes, linha inválida, pula
                    continue;
                }
                // Extrai as 3 partes e remove espaços
                String hora = partes[0].trim();
                String resultado = partes[1].trim();
                String palavra = partes[2].trim();
                
                if (hora.isEmpty() || resultado.isEmpty() || palavra.isEmpty()) {
                    continue;
                }

                if (resultado.equals("VITÓRIA") || resultado.equals("VITORIA")){
                    System.out.println(contador + ". " + hora + " - " + resultado + " - " + palavra);
                    vitorias++;
                    contador++;
                } else if (resultado.equals("DERROTA")) {
                    System.out.println(contador + ". " + hora + " - " + resultado + " - " + palavra);
                    derrotas++;
                    contador++;
                }
            }
            
            int total = vitorias + derrotas;
            double taxaSucesso = total > 0 ? (vitorias * 100.0 / total) : 0;
            
            imprimirCabecalho("RESUMO GERAL");
            System.out.println("Total de jogos: " + total);
            System.out.println("Vitorias: " + vitorias);
            System.out.println("Derrotas: " + derrotas);
            System.out.printf("Taxa de sucesso: %.1f%%\n", taxaSucesso);
            
        } catch (Exception e) {
            System.out.println("ERRO ao ler ficheiro de estatisticas!");
        }
    }
    
    @Override
    public boolean validarEntrada(String entrada) {
        if (entrada == null || entrada.trim().isEmpty()) {
            return false;
        }
        
        try {
            int opcao = Integer.parseInt(entrada.trim());
            return opcao >= 1 && opcao <= 3;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    private void imprimirCabecalho(String texto) {
        System.out.println("\n" + "=".repeat(40));
        System.out.println(texto);
        System.out.println("=".repeat(40));
    }
    
    private char lerLetra() {
        System.out.print("\nDigite uma letra: ");
        String entrada = scanner.nextLine().trim().toUpperCase();
        
        if (entrada.length() != 1) {
            System.out.println("ERRO: Digite apenas UMA letra!");
            return '\0';
        }
        
        char letra = entrada.charAt(0);
        
        if (!Character.isLetter(letra)) {
            System.out.println("ERRO: Digite apenas letras!");
            return '\0';
        }
        
        return letra;
    }
    
    private void mostrarDespedida() {
        System.out.println("\n" + "═".repeat(31));
        System.out.println("ATÉ BREVE!");
        System.out.println("═".repeat(31));
        System.out.println("Obrigado por jogar o Jogo da Forca!");
        
        File ficheiro = new File("Estatisticas_Jogo/estatisticas.txt");
        
        if (ficheiro.exists() && ficheiro.length() > 0) {
            try (Scanner leitor = new Scanner(ficheiro, "UTF-8")) {
                int totalJogos = 0;
                int vitorias = 0;
                String ultimaPalavra = "";
                String ultimoResultado = "";
                
                while (leitor.hasNextLine()) {
                    String linha = leitor.nextLine().trim();
                    
                    if (linha.isEmpty()) {
                        continue;
                    }
                    
                    String[] partes = linha.split(",");
                    
                    if (partes.length == 3) {
                        String resultado = partes[1].trim();
                        String palavra = partes[2].trim();

                        if (resultado.equals("VITÓRIA") || resultado.equals("VITORIA")) {
                            vitorias++;
                            totalJogos++;
                        } else if (resultado.equals("DERROTA")) {
                            totalJogos++;
                        }
                        
                        ultimaPalavra = palavra;
                        ultimoResultado = resultado;
                    }
                }
                
                if (totalJogos > 0) {
                    System.out.println("Estatísticas guardadas no ficheiro:");
                    System.out.println("- Jogos: " + totalJogos);
                    System.out.println("- Vitórias: " + vitorias);
                    System.out.println("- Última palavra: " + ultimaPalavra + " (" + ultimoResultado + ")");
                }
                
            } catch (Exception e) {
                // Se houver erro ao ler, apenas não mostra estatísticas
            }
        }
        
        System.out.println("Desenvolvido por: Kelly Piacheski de Abreu Wolmer");
        System.out.println("Sistema encerrado.");
    }
}

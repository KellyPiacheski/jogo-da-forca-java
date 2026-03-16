import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe que implementa a lógica principal do jogo da forca.
 * Gere o estado do jogo, tentativas do jogador e verifica condicoes de vitoria/derrota.
 * 
 * @author Kelly Piacheski de Abreu Wolmer
 * @version 1.0
 */
public class JogoForca implements JogoForcaInterface {
    
    /** MODO DEBUG - Ativar para mostrar palavra secreta (apenas para testes!) */
    private static final boolean DEBUG_MODE = false;
    
    /** Palavra secreta a ser adivinhada */
    private String palavraSecreta;
    
    /** Array de caracteres representando a palavra revelada progressivamente */
    private char[] palavraRevelada;
    
    /** Lista de letras já tentadas pelo jogador */
    private List<Character> letrasTentadas;
    
    /** Numero de tentativas restantes (máximo 6 erros) */
    private int tentativasRestantes;
    
    /** Indica se o jogo terminou */
    private boolean jogoTerminado;
    
    /** Indica se o jogador venceu */
    private boolean jogadorVenceu;
    
    /** Referencia ao gestor de palavras para poder usar os métodos da classe */
    private GestorPalavras gestorPalavras;
    
    /** Hora de inicio do jogo no formato HH:mm:ss */
    private String horaInicio;
    
    /** Contador de jogos realizados (para diferenciar primeiro jogo) */
    private int numeroJogo;
    
    /**
     * Construtor da classe JogoForca.
     * Inicializa o jogo com valores padrão.
     * 
     * @param gestorPalavras Instância do gestor de palavras
     */
    public JogoForca(GestorPalavras gestorPalavras) {
        this.gestorPalavras = gestorPalavras;
        this.letrasTentadas = new ArrayList<>();
        this.tentativasRestantes = 6;
        this.jogoTerminado = false;
        this.jogadorVenceu = false;
        this.numeroJogo = 0;
    }
    
    // ==================== GETTERS ====================
    
    public String getPalavraSecreta() {
        return palavraSecreta;
    }
    
    public char[] getPalavraRevelada() {
        return palavraRevelada;
    }
    
    public List<Character> getLetrasTentadas() {
        return letrasTentadas;
    }
    
    public int getTentativasRestantes() {
        return tentativasRestantes;
    }
    
    public boolean isJogoTerminado() {
        return jogoTerminado;
    }
    
    public boolean isJogadorVenceu() {
        return jogadorVenceu;
    }
    
    public GestorPalavras getGestorPalavras() {
        return gestorPalavras;
    }
    
    public String getHoraInicio() {
        return horaInicio;
    }
    
    public boolean isFirstGame() {
        return numeroJogo == 1;
    }
    
    // ==================== MÉTODOS DA LÓGICA DO JOGO ====================
    
    @Override
    public boolean inicializarJogo() {
        palavraSecreta = gestorPalavras.escolherPalavraAleatoria();
        
        if (palavraSecreta == null) {
            return false;
        }
        
        palavraRevelada = new char[palavraSecreta.length()]; // criar array de traços ['_', '_', '_', '_']
        for (int i = 0; i < palavraRevelada.length; i++) {
            palavraRevelada[i] = '_';
        }
        
        letrasTentadas.clear();
        tentativasRestantes = 6;
        jogoTerminado = false;
        jogadorVenceu = false;
        
        LocalTime agora = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        horaInicio = agora.format(formatter);
        
        numeroJogo++;
        
        if (numeroJogo == 1) {
            System.out.println("\n=== INICIANDO NOVO JOGO ===");
            System.out.println("Escolhendo palavra aleatória...");
            System.out.println("Palavra selecionada! (" + palavraSecreta.length() + " letras)");
            
            if (DEBUG_MODE) {
                System.out.println("\n[DEBUG] Palavra secreta: " + palavraSecreta + " [DEBUG]");
            }
            
            System.out.println("\nRegras:");
            System.out.println("- Adivinhe a palavra letra por letra");
            System.out.println("- Você tem 6 tentativas erradas");
            System.out.println("- Resultado será guardado no ficheiro estatísticas.txt");
            System.out.println("Boa sorte!\n");
        } else {
            System.out.println("\n=== NOVO JOGO ===");
            System.out.println("Escolhendo palavra aleatória...");
            System.out.println("Palavra selecionada! (" + palavraSecreta.length() + " letras)");
            
            if (DEBUG_MODE) {
                System.out.println("[DEBUG] Palavra secreta: " + palavraSecreta + " [DEBUG]\n");
            }
        }
        
        return true;
    }
    
    @Override
    public void processarTentativa(char letra) {
        letra = Character.toUpperCase(letra);
        
        if (letrasTentadas.contains(letra)) {
            System.out.println("\nVocê já tentou a letra '" + letra + "'!");
            return;
        }
        
        letrasTentadas.add(letra);
        
        if (verificarLetra(letra)) {
            revelarLetras(letra);
            int ocorrencias = contarOcorrencias(letra);
            
            System.out.println("\n=== LETRA ENCONTRADA! ===");
            System.out.println("Muito bem! A letra '" + letra + "' existe na palavra!");
            
            if (ocorrencias == 1) {
                System.out.println("Encontrada " + ocorrencias + " ocorrência.");
            } else {
                System.out.println("Encontradas " + ocorrencias + " ocorrências.");
            }
            
            imprimirPalavra();
            System.out.println("Tentativas restantes: " + tentativasRestantes);
            imprimirLetrasTentadas();
            mostrarForca();
            
            if (verificarVitoria()) {
                jogoTerminado = true;
                jogadorVenceu = true;
                mostrarVitoria();
                return;
            }
            
        } else {
            tentativasRestantes--;
            
            if (verificarDerrota()) {
                jogoTerminado = true;
                jogadorVenceu = false;
                mostrarDerrota(letra);
                return;
            }
            
            System.out.println("\n=== LETRA NÃO ENCONTRADA ===");
            System.out.println("A letra '" + letra + "' não existe na palavra.");
            System.out.println("Tentativas restantes: " + tentativasRestantes);
            
            imprimirPalavra();
            imprimirLetrasTentadas();
            mostrarForca();
        }
    }
    
    @Override
    public boolean verificarLetra(char letra) {
        return palavraSecreta.indexOf(letra) >= 0;
    }
    // indexOf() ≥ 0 = letra existe na palavra secreta
    
    @Override
    public boolean verificarVitoria() {
        for (char c : palavraRevelada) {
            if (c == '_') { // Ainda tem _? Não ganhou.
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean verificarDerrota() {
        return tentativasRestantes <= 0;
    }
    // true se tentativasRestantes ≤ 0 (GAME OVER)

    
    private void imprimirPalavra() { //Imprime estado atual da palavra (letras reveladas + traços).
        System.out.print("Palavra: ");
        for (char c : palavraRevelada) {
            System.out.print(c + " ");
        }
        System.out.println();
    }
    
    private void imprimirLetrasTentadas() {
        if (letrasTentadas.isEmpty()) {
            System.out.println("Letras tentadas: (nenhuma)");
        } else {
            System.out.print("Letras tentadas: ");
            for (int i = 0; i < letrasTentadas.size(); i++) {
                System.out.print(letrasTentadas.get(i));
                if (i < letrasTentadas.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }
    
    @Override
    public void mostrarEstado() {
        System.out.println("\n=== ESTADO DO JOGO ===");
        imprimirPalavra();
        System.out.println("Tentativas restantes: " + tentativasRestantes);
        imprimirLetrasTentadas();
        System.out.println("Hora de inicio: " + horaInicio);
    }
    
    public void mostrarEstadoInicial() {
        imprimirPalavra();
        System.out.println("Tentativas restantes: " + tentativasRestantes);
        System.out.println("Letras tentadas: (nenhuma)");
    }
    
    @Override
    public void mostrarForca() {
        int erros = 6 - tentativasRestantes;
        
        System.out.println("\n +---+");
        System.out.println(" |   |");
        
        if (erros >= 1) {
            System.out.println(" O   |");
        } else {
            System.out.println("     |");
        }
        
        if (erros == 2) {
            System.out.println(" |   |");
        } else if (erros == 3) {
            System.out.println(" |\\  |");
        } else if (erros >= 4) {
            System.out.println("/|\\  |");
        } else {
            System.out.println("     |");
        }
        
        if (erros == 5) {
            System.out.println("/    |");
        } else if (erros >= 6) {
            System.out.println("/ \\  |");
        } else {
            System.out.println("     |");
        }
        
        System.out.println("     |");
        System.out.println("=========");
        
        if (tentativasRestantes == 1) {
            System.out.println("\nULTIMA TENTATIVA!");
        }
    }
    
    @Override
    public void revelarLetras(char letra) { // troca _ por letra
        for (int i = 0; i < palavraSecreta.length(); i++) {
            if (palavraSecreta.charAt(i) == letra) {
                palavraRevelada[i] = letra;
            }
        }
    }
    
    @Override
    public int obterLetrasCorretas() { //Conta letras únicas tentadas que existem na palavra secreta.
        int corretas = 0;
        for (Character letra : letrasTentadas) {
            if (palavraSecreta.indexOf(letra) >= 0) {
                corretas++;
            }
        }
        return corretas;
    }
    
    @Override
    public int obterLetrasErradas() {
        return 6 - tentativasRestantes;
    }
    
    private int contarOcorrencias(char letra) {
        int count = 0;
        for (char c : palavraSecreta.toCharArray()) {
            //toCharArray() é um método da classe String que transforma uma String num array de char.
            if (c == letra) {
                count++;
            }
        }
        return count;
    }
    
    private void mostrarVitoria() {
        System.out.println("\n=== PARABÉNS! VOCÊ VENCEU! ===");
        System.out.println("Palavra completa: " + palavraSecreta);
        mostrarEstatisticasFinais();
        guardarEstatistica();
        System.out.println("\nParabéns! Você conseguiu!");
    }
    
    private void mostrarDerrota(char letraErrada) {
        System.out.println("\n=== GAME OVER ===");
        System.out.println("A letra '" + letraErrada + "' não existe na palavra.");
        System.out.println("Você perdeu!");
        mostrarForca();
        System.out.println("\nA palavra era: " + palavraSecreta);
        mostrarEstatisticasFinais();
        guardarEstatistica();
        System.out.println("\nMais sorte na próxima vez!");
    }
    
    private void mostrarEstatisticasFinais() {
        LocalTime agora = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String horaFim = agora.format(formatter);
        
        System.out.println("═".repeat(31));
        System.out.println("ESTATISTICAS DO JOGO");
        System.out.println("═".repeat(31));
        System.out.println("Palavra: " + palavraSecreta);
        
        System.out.print("Letras tentadas: ");
        for (int i = 0; i < letrasTentadas.size(); i++) {
            System.out.print(letrasTentadas.get(i));
            if (i < letrasTentadas.size() - 1) {
                System.out.print(", ");
            }
        }
        System.out.println(" (" + letrasTentadas.size() + " letras)");
        
        System.out.println("Tentativas corretas: " + obterLetrasCorretas());
        System.out.println("Tentativas erradas: " + obterLetrasErradas());
        System.out.println("Resultado: " + (jogadorVenceu ? "VITÓRIA" : "DERROTA"));
        System.out.println("Hora de início: " + horaInicio);
        System.out.println("Hora de fim: " + horaFim);
    }
    
    public void guardarEstatistica() {
        System.out.println("Guardando resultado no ficheiro estatísticas.txt...");
        
        try {
            File diretorio = new File("Estatisticas_Jogo");
            if (!diretorio.exists()) {
                diretorio.mkdir();
            }
            
            String resultado = jogadorVenceu ? "VITÓRIA" : "DERROTA";
            String linha = horaInicio + "," + resultado + "," + palavraSecreta + "\n";
            
            try (FileWriter writer = new FileWriter("Estatisticas_Jogo/estatisticas.txt", true)) {
                writer.write(linha);
            }
            
            System.out.println("Resultado guardado com sucesso!");
            
        } catch (IOException e) {
            System.out.println("ERRO ao guardar estatísticas: " + e.getMessage());
        }
    }
}

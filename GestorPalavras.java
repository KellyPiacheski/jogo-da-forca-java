import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Classe responsavel pela gestao de palavras do jogo da forca.
 * Implementa o padrao Singleton para garantir uma unica instancia.
 * Carrega palavras de um ficheiro de texto e permite selecionar palavras aleatoriamente.
 * 
 * DESIGN PATTERN: Singleton
 * - Garante que apenas uma instancia desta classe existe
 * - Fornece ponto de acesso global atraves do metodo obterInstancia()
 * - Evita multiplos carregamentos do ficheiro de palavras
 * 
 * @author Kelly Piacheski de Abreu Wolmer
 * @version 1.0
 */
public class GestorPalavras implements GestorPalavrasInterface {
    
    /** Unica instancia da classe (Singleton Pattern) - pertence à classe, não ao objeto */
    private static GestorPalavras instanciaUnica = null;
    
    /** Lista de palavras carregadas do ficheiro */
    private List<String> palavras;
    
    /** Caminho do ficheiro de palavras */
    private String ficheiroPalavras;
    
    /** Palavra atualmente selecionada para o jogo */
    private String palavraAtual;
    
    /**
     * Construtor privado da classe GestorPalavras.
     * Privado para impedir instanciacao direta (parte do Singleton Pattern).
     * Inicializa a lista de palavras vazia e define o caminho do ficheiro.
     * 
     * @param ficheiroPalavras Caminho do ficheiro contendo as palavras
     */
    private GestorPalavras(String ficheiroPalavras) {
        this.palavras = new ArrayList<>();
        this.ficheiroPalavras = ficheiroPalavras;
        this.palavraAtual = null;
    }
    
    /**
     * Obtem a unica instancia de GestorPalavras (Singleton Pattern).
     * Se a instancia não existe, cria uma nova.
     * Se ja existe, retorna a instancia existente.
     * Este e o unico ponto de acesso para obter um GestorPalavras.
     * 
     * @param ficheiroPalavras Caminho do ficheiro de palavras
     * @return A unica instancia de GestorPalavras
     */
    public static GestorPalavras obterInstancia(String ficheiroPalavras) {
        if (instanciaUnica == null) {
            instanciaUnica = new GestorPalavras(ficheiroPalavras);
        }
        return instanciaUnica;
    }
    
    // ==================== GETTERS ====================
    
    public List<String> getPalavras() {
        return palavras;
    }
    
    public String getFicheiroPalavras() {
        return ficheiroPalavras;
    }
    
    public String getPalavraAtual() {
        return palavraAtual;
    }
    
    // ==================== MÉTODOS DA INTERFACE ====================
    
    @Override
    public boolean carregarPalavras() {
        File ficheiro = new File(ficheiroPalavras);
        
        if (!ficheiro.exists()) {
            System.out.println("ERRO: Ficheiro '" + ficheiroPalavras + "' nao encontrado!");
            System.out.println("Verifique se o ficheiro está na raiz do projeto.");
            return false;
        }
        
        if (ficheiro.length() == 0) {
            System.out.println("ERRO: Ficheiro '" + ficheiroPalavras + "' esta vazio!");
            System.out.println("Adicione pelo menos uma palavra ao ficheiro.");
            return false;
        }

        // construtor da classe Scanner que aceita um File e uma String com o charset
        try (Scanner scanner = new Scanner(ficheiro, "UTF-8")) {
            
            palavras.clear(); // garantir que a lista vazia antes de carregar o ficheiro
            int linhasIgnoradas = 0;
            int linhaAtual = 0;
            
            while (scanner.hasNextLine()) {
                linhaAtual++;
                String linha = scanner.nextLine().trim();
                
                if (linha.isEmpty()) {
                    linhasIgnoradas++;
                    continue;
                }
                
                String palavra = linha.toUpperCase().replaceAll("[^A-ZÃÁÀÂÊÉÍÓÔÕÚÇ]", "");
                palavra = removerAcentos(palavra);
                
                if (palavra.isEmpty()) {
                    linhasIgnoradas++;
                    continue;
                }
                
                if (palavra.length() < 2) {
                    linhasIgnoradas++;
                    continue;
                }
                
                palavras.add(palavra);
            }
            
            if (palavras.isEmpty()) {
                System.out.println("ERRO: Ficheiro '" + ficheiroPalavras + "' nao contém palavras válidas!");
                System.out.println("Todas as " + linhaAtual + " linhas foram ignoradas.");
                System.out.println("Adicione pelo menos uma palavra com 2+ letras.");
                return false;
            }
            
            System.out.println("Ficheiro '" + ficheiroPalavras + "' carregado com sucesso!");
            if (linhasIgnoradas > 0) {
                System.out.println("Linhas ignoradas: " + linhasIgnoradas);
            }
            
            return true;
            
        } catch (FileNotFoundException e) { // garantia extra além do exits().
            System.out.println("ERRO: Ficheiro '" + ficheiroPalavras + "' nao encontrado!");
            System.out.println("Verifique se o ficheiro está na raiz do projeto.");
            return false;
        } catch (Exception e) {
            System.out.println("ERRO ao ler ficheiro '" + ficheiroPalavras + "'!");
            System.out.println("O ficheiro pode estar corrompido.");
            return false;
        }
    }
    
    @Override
    public String escolherPalavraAleatoria() {
        if (palavras.isEmpty()) {
            // Protege contra crash: no Random nextInt(0) lança IllegalArgumentException
            System.out.println("ERRO: Nenhuma palavra disponível!");
            return null;
        }
        
        Random random = new Random();
        int indice = random.nextInt(palavras.size());
        palavraAtual = palavras.get(indice);
        
        return palavraAtual;
    }
    
    @Override
    public int obterTotalPalavras() {
        return palavras.size();
    }
    
    @Override
    public boolean validarFicheiro() {
        File ficheiro = new File(ficheiroPalavras);
        return ficheiro.exists() && ficheiro.isFile();
    }
    
    private String removerAcentos(String palavra) {
        if (palavra == null) {
            return null;
        }
        
        String resultado = palavra;
        resultado = resultado.replace('Á', 'A');
        resultado = resultado.replace('À', 'A');
        resultado = resultado.replace('Ã', 'A');
        resultado = resultado.replace('Â', 'A');
        resultado = resultado.replace('É', 'E');
        resultado = resultado.replace('Ê', 'E');
        resultado = resultado.replace('Í', 'I');
        resultado = resultado.replace('Ó', 'O');
        resultado = resultado.replace('Ô', 'O');
        resultado = resultado.replace('Õ', 'O');
        resultado = resultado.replace('Ú', 'U');
        resultado = resultado.replace('Ç', 'C');
        
        return resultado;
    }
}

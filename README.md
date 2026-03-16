# Jogo da Forca 🪢

Jogo da Forca desenvolvido em Java como projeto final da unidade de Programação Orientada a Objetos do curso de Software Developer (Desenvolvimento Web Full-Stack) da CESAE Digital — programa Reskilling 4 Employment.

## Como jogar

1. O programa escolhe uma palavra aleatória do ficheiro `palavras.txt`
2. O jogador tenta adivinhar a palavra letra por letra
3. São permitidos no máximo **6 erros**
4. O resultado de cada jogo é guardado automaticamente num ficheiro de estatísticas

## Funcionalidades

- Menu principal com 3 opções: Novo Jogo, Ver Estatísticas e Sair
- Palavras carregadas de ficheiro externo (`palavras.txt`)
- Desenho ASCII da forca atualizado a cada erro
- Registo automático de resultados com hora de início e fim
- Histórico de jogos com taxa de sucesso
- Validação de entradas do utilizador

## Design Patterns utilizados

- **Singleton** — `GestorPalavras` garante uma única instância durante toda a execução, evitando múltiplos carregamentos do ficheiro de palavras

## Estrutura do projeto

```
├── Main.java                    # Ponto de entrada da aplicação
├── ExecutaJogo.java             # Controlador principal e menu
├── ExecutaJogoInterface.java    # Interface do controlador
├── JogoForca.java               # Lógica do jogo
├── JogoForcaInterface.java      # Interface do jogo
├── GestorPalavras.java          # Gestão de palavras (Singleton)
├── GestorPalavrasInterface.java # Interface do gestor
└── palavras.txt                 # Lista de palavras do jogo
```

## Como executar

```bash
# Compilar
javac *.java

# Executar
java Main
```

## Tecnologias

- Java
- Programação Orientada a Objetos (POO)
- Interfaces
- Tratamento de exceções
- Leitura e escrita de ficheiros

## Autora

Kelly Piacheski de Abreu Wolmer

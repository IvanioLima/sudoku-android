# Sudoku Android

Aplicativo nativo para Android desenvolvido em **Kotlin** com **Jetpack Compose** e **Material 3**.

## Funcionalidades

- **4 Níveis de Dificuldade**: Fácil, Médio, Difícil e Especialista — gerador próprio com verificação de **solução única garantida**.
- **Modo Lápis (Anotações)**: Micro-grade 3×3 dentro de cada célula com limpeza automática de notas ao preencher um número na mesma linha, coluna ou bloco, além de opção para **preencher auto-notas** de candidatos.
- **Cronômetro com Pausa**: Oculta o tabuleiro durante a pausa e pausa automaticamente ao minimizar o aplicativo.
- **Dicas Inteligentes (Hint)**: Prioriza a célula selecionada ou escolhe a célula mais restrita do tabuleiro, explicando o raciocínio (ex.: *único candidato*, *único lugar no bloco/linha/coluna*).
- **Verificação de Erros e Limite de Vidas**: Destaque em tempo real de conflitos e números incorretos, contador de erros (3 vidas configurável) e opção de Segunda Chance.
- **Desfazer / Refazer e Apagar**: Histórico completo de jogadas (até 100 passos).
- **Estatísticas e Salvamento Automático**: Jogos iniciados, vitórias, taxa de vitória, melhor tempo (recorde), tempo médio, sequência de vitórias e botão **Continuar Jogo** na tela inicial.
- **3 Temas + Vibração**: Claro, Escuro e Sépia (estilo caderno clássico), além de feedback tátil configurável.

## Arquitetura

- `domain/` — Motor puro em Kotlin (`SudokuGenerator`, `SudokuBoard`, modelos de célula, dificuldade, configurações e estatísticas), 100% coberto por testes unitários na JVM.
- `data/` — Persistência local (`SudokuRepository`) usando `SharedPreferences` + JSON para partida salva, recordes e preferências.
- `ui/` — Interface declarativa com Jetpack Compose + Material 3 (`HomeScreen`, `GameScreen`, `StatsScreen`, `SettingsScreen`, `SudokuGrid` e `SudokuViewModel`).

## Como compilar e testar

Requisitos: JDK 17+, Android SDK (API 35) ou Android Studio Ladybug+.

```bash
# Rodar testes unitários
./gradlew testDebugUnitTest

# Gerar APK de debug
./gradlew assembleDebug
```

O APK gerado ficará em `app/build/outputs/apk/debug/app-debug.apk`.

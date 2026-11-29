# Validação da demonstração

Em 29 de novembro de 2026, no Windows 11, o Gradle Wrapper 9.6.1 com JDK 21 executou `assembleDebug testDebugUnitTest lintDebug connectedDebugAndroidTest`. O resultado foi **BUILD SUCCESSFUL**. O emulador escolhido foi DevFest_API_35, Android 15 x86_64.

| Verificação | Evidência local |
| --- | --- |
| Testes JVM | 6 testes, 0 falhas. Rotação nos limites de ano, alternância local, carregamento e sucesso, erro, cancelamento ao mudar a atitude e timer com relógio virtual. |
| Instrumentação | 7 testes, 0 erros, falhas ou testes ignorados. Robot da Home ao timer e às preferências, recriação da Activity, persistência, recursos em três idiomas, estados carregando/indisponível e cliente HTTP com servidor de teste. |
| Backend | 4 testes Python passaram. Validam o formato do pedido, idioma, chave ausente, retorno válido, falha de transporte e resposta inválida. O transporte até o Google foi substituído no teste. |
| Lint Android | 0 erros e 11 avisos. Incluem versões mais recentes disponíveis, compatibilidade com APIs antigas e sugestões de manutenção. |
| Build | APK de demonstração gerado com endpoint vazio. O app escolhe reflexões locais e não inicia conexões com modelos nesse modo. |

## Evidências visuais

As capturas de início, timer, configurações e segunda reflexão são screenshots do emulador. As capturas `loading.png` e `unavailable.png` mostram a tela Compose real executada no mesmo emulador com estados fornecidos pelo teste instrumentado. Elas documentam a apresentação do estado, sem representar chamadas ao Gemini.

Os relatórios completos podem ser reproduzidos em `app/build/reports/tests/testDebugUnitTest/`, `app/build/reports/androidTests/connected/` e `app/build/reports/lint-results-debug.html`. Cada execução do [pipeline](https://github.com/yguioliveira/MindfulDays/actions/workflows/android.yml) identifica o commit testado.

## Escopo

A suíte valida a emissão do evento de conclusão do timer. O resultado audível depende da saída de som do aparelho. O agendamento usa permissões do sistema e entrega inexata. A geração contra o Gemini real permanece sem teste. A demonstração e a suíte automatizada dispensam chave, faturamento e dados pessoais.

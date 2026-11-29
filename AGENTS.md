# MindfulDays

Aplicativo Android nativo no pacote dev.mindfuldays.app. Use o Gradle Wrapper com JDK 21 e o SDK 37.0. A Activity conecta os ViewModels à navegação das três telas. Practice.kt concentra a rotação, os estados imutáveis e o relógio monotônico. ReflectionClient fala com o adaptador Python. Preferences e Reminders cuidam das preferências e alarmes do Android.

- Preserve o índice (dia do ano − 1) módulo 9, o cronômetro de dez minutos e os dois lembretes independentes.
- Use eventos e StateFlow para trabalho assíncrono. Relance cancelamentos. Separe mensagens locais das respostas remotas.
- Use tokens de Theme.kt e os três conjuntos de strings. Teste tema escuro, textos longos e navegação de retorno.
- Nunca acrescente chaves a recursos, BuildConfig ou APK. O servidor lê somente MINDFULDAYS_GEMINI_KEY. Testes e CI usam doubles e não consultam modelos.
- Preserve os créditos e a referência ao commit do workshop no README. Imagens de evidência devem vir de execução real.

## Validação

Execute `./gradlew assembleDebug testDebugUnitTest lintDebug`, `./gradlew connectedDebugAndroidTest`, `python -m unittest discover -s backend -v` e `python scripts/check_secrets.py`. No Windows use gradlew.bat. A publicação de APK é manual e exige confirmação dos resultados e do destino.

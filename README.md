<p align="center">
  <img src="docs/assets/banner.webp" width="100%" alt="MindfulDays, app Android em Kotlin e Jetpack Compose, a partir do workshop de Angélica Oliveira no DevFest Campinas 2026. Telas da atitude do dia e do timer.">
</p>

# MindfulDays

Uma prática curta para fazer no intervalo do dia. O MindfulDays apresenta uma das nove atitudes de mindfulness de Jon Kabat-Zinn, oferece uma pergunta ou observação para levar consigo e abre uma sessão de meditação de dez minutos. Funciona desde a primeira abertura, inclusive offline.

**[Baixar o APK de demonstração](https://github.com/yguioliveira/MindfulDays/releases)** · [Origem e contribuição](#origem-e-contribuição) · [Arquitetura](#arquitetura) · [Qualidade](#qualidade)

| Atitude do dia | Meditação | Lembretes |
| --- | --- | --- |
| ![Atitude do dia no emulador](docs/screenshots/home-light.png) | ![Timer de dez minutos](docs/screenshots/timer-light.png) | ![Preferências de lembretes](docs/screenshots/settings-light.png) |

## Origem e contribuição

Este app **não é uma criação original minha**: foi desenvolvido a partir do workshop de **Angélica Oliveira no DevFest Campinas 2026**. O trabalho neste repositório foi transformar o material em um app compilado e testado, com auxílio de agentes de programação.

| Vem do workshop | Acrescentado nesta implementação |
| --- | --- |
| Conceito do app e as três telas | Textos locais em três idiomas |
| Tokens visuais | Identificação da origem de cada reflexão |
| Rotação das nove atitudes | Backend intermediário para o Gemini |
| Proposta de testes com Robot Pattern | Captura dos estados de falha e validação no emulador |

O material declara licença MIT nos READMEs ([material original no commit ae7e0e1](https://github.com/angelica-oliv/mindfuldays-workshop/tree/ae7e0e19ebc883ccc089e62ea9d6b6357dd61a7a)). O formulário específico do evento foi omitido. As imagens desta página foram capturadas do aplicativo.

## Experiência

A atitude muda com a data local. Cada uma tem uma descrição e duas reflexões editoriais, identificadas na tela como locais. O timer permite iniciar, pausar, continuar e voltar a 10:00. Um sinal sonoro marca o término enquanto o processo está ativo. Dois lembretes independentes permitem escolher um horário para a atitude diária e outro para meditar. O Android gerencia a permissão e a entrega das notificações.

O aplicativo acompanha o tema do sistema e oferece português, inglês e espanhol. [Galeria de capturas do emulador](docs/screenshots/)

## Experimentar

Baixe o APK de demonstração na seção [Releases](https://github.com/yguioliveira/MindfulDays/releases). Em um dispositivo Android 7 ou superior com depuração USB autorizada:

```sh
adb install -r MindfulDays-demo.apk
adb shell am start -n dev.mindfuldays.app/.MainActivity
```

Para desenvolver, abra a raiz do repositório no Android Studio. Use JDK 21, Android SDK Platform 37.0 e Build-Tools 36.0.0. Selecione o módulo `app` e um dispositivo. No Windows, `Abrir-MindfulDays.cmd` abre o projeto. O Wrapper baixa o Gradle e as dependências no primeiro build.

```sh
./gradlew assembleDebug
./gradlew installDebug
```

No Windows, substitua `./gradlew` por `.\gradlew.bat`.

## Arquitetura

Kotlin, Jetpack Compose e Material 3 em um módulo Android nativo. A Activity conecta navegação e ViewModels. A tela inicial recebe estado imutável e eventos. O repositório calcula o índice da atitude com `(diaDoAno − 1) mod 9`. Coroutines e StateFlow coordenam a reflexão em andamento, a troca de dia e o relógio monotônico do timer. SharedPreferences guarda os lembretes. AlarmManager os reagenda após disparo, reinicialização ou mudança de horário.

O adaptador Python usa a biblioteca padrão e atende apenas em loopback. O cliente envia o número da atitude e o idioma. O servidor valida ambos, monta o prompt e solicita ao Gemini até duas frases. Falhas de conexão, resposta inválida ou indisponibilidade do modelo devolvem o controle à leitura local.

## Gemini opcional

O APK da release usa exclusivamente o catálogo local. Para testar o caminho de rede, use uma chave dedicada no **ambiente do processo do servidor**. A chamada ao botão Gemini pode consumir a quota dessa chave. A chave nunca é uma propriedade do Gradle.

1. No terminal do backend, defina `MINDFULDAYS_GEMINI_KEY` pelo gerenciador de segredos de sua preferência. Em PowerShell 7, `$env:MINDFULDAYS_GEMINI_KEY = Read-Host -MaskInput` permite a entrada sem eco.
2. Na raiz, execute `python backend/server.py`. O servidor escuta em 127.0.0.1:8787. Sem a variável, ele responde com indisponibilidade.
3. Em outro terminal, com apenas o dispositivo de teste conectado, execute os comandos abaixo. O túnel ADB mantém o serviço local ao notebook.

```sh
adb reverse tcp:8787 tcp:8787
./gradlew -PreflectionEndpoint=http://127.0.0.1:8787/reflection installDebug
```

Abra o app e toque no botão Gemini. O build sem `-PreflectionEndpoint` volta ao modo local. Ao encerrar, pare o servidor e remova o túnel com `adb reverse --remove tcp:8787`. O adaptador foi projetado para desenvolvimento local. A publicação de um serviço multiusuário exigiria autenticação e controle de quota.

## Qualidade

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
python -m unittest discover -s backend -v
python scripts/check_secrets.py
```

Os testes JVM exercitam a rotação anual, os estados da reflexão e a passagem do tempo com relógio controlado. Os testes no Android verificam navegação com Robot Pattern, pausa e reset, recriação da Activity, preferências, recursos traduzidos e respostas HTTP locais. Os testes do adaptador substituem o transporte até o Google. [Relatório de validação](docs/VALIDACAO.md)

O [workflow Android](.github/workflows/android.yml) verifica o histórico Git, executa testes, lint e build, inicia um emulador API 35 e guarda o APK como artefato. As Actions estão fixadas por commit e têm acesso de leitura ao repositório. Releases são manuais.

## Limites desta versão

A integração com o serviço Gemini real depende de uma chave e de acesso ao modelo do workshop. A suíte usa transporte controlado. O timer continua ao navegar entre telas, mas o processo pode ser encerrado pelo Android. O som respeita o volume de mídia. Lembretes são alarmes inexatos e podem atrasar sob economia de bateria. O APK de demonstração tem assinatura de depuração e não é uma distribuição da Play Store.

## Licença

[Licença MIT](LICENSE), com os créditos do workshop e desta implementação · [Licença do Gradle Wrapper](gradle/LICENSE)

# WRAITH

Launcher Android para **Kali NetHunter Rootless**, feito para o **Redmi Note 11 (spes)**.
Ele conversa com o Kali pelo Termux (`RUN_COMMAND`) e reúne, num só app: atalhos de
ferramentas, terminal, instalação/atualização de pacotes e relatórios de execução.

- Versão atual: **2.2**
- Pacote: `com.spook.kalilauncher`
- Android 10+ (`minSdk 29`), alvo API 36

## Recursos

- **Início:** atalhos para o shell do Kali (`nh`), shell root (`nh -r`), KEX e
  ferramentas favoritas.
- **Ferramentas:** catálogo de ferramentas do Kali com instalação, remoção e
  atualização via `apt-get` (e `pip3` quando a ferramenta só existe no PyPI).
- **Terminal:** executa comandos no Kali e mostra a saída; comandos longos rodam em
  segundo plano com captura.
- **Relatórios:** cada execução capturada gera um relatório com saída, erro e código
  de retorno.
- **Ajustes:** preferências do launcher, wordlists, senha do KEX e informações do
  dispositivo.

## Requisitos

- Redmi Note 11 (spes) ou outro Android 10+ com o Kali instalado.
- [Termux](https://termux.dev/) com `allow-external-apps=true`.
- Kali NetHunter Rootless (`nh` disponível no Termux).
- Permissão `com.termux.permission.RUN_COMMAND` (o app pede na primeira execução).

## Build

```bash
./gradlew assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/app-debug.apk`. É um projeto Gradle/Kotlin
com Jetpack Compose (Material 3).

## Estrutura

```
app/src/main/java/com/spook/kalilauncher/
├── MainActivity.kt        # navegação entre as abas
├── KaliCommands.kt        # comandos executados no Kali (nh / nh -r)
├── TermuxBridge.kt        # ponte RUN_COMMAND com o Termux
├── CaptureReceiver.kt     # captura da saída dos comandos em segundo plano
├── ReportStore.kt         # armazenamento dos relatórios
├── ToolCatalog.kt         # catálogo de ferramentas
├── LauncherPrefs.kt       # preferências
└── ui/                    # telas Compose (Início, Ferramentas, Terminal, Relatórios, Ajustes)
```

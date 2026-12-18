package com.spook.kalilauncher

/** Comandos que serão rodados no Termux contra o Kali instalado (NetHunter Rootless). */
object KaliCommands {

    /** Escapa uma string para uso seguro como argumento no shell do Termux. */
    private fun q(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    /** Roda no Kali como usuário kali. */
    private fun shell(cmd: String): String = "nh ${q(cmd)}"

    /** Roda no Kali como root (root dentro do proot). */
    private fun root(cmd: String): String = "nh -r ${q(cmd)}"

    fun openShell(): String = "nh"

    fun openRootShell(): String = "nh -r"

    /** Abre a ferramenta e, ao sair dela, cai no shell do Kali. */
    fun runTool(bin: String): String = shell("$bin; exec bash -l")

    fun install(pkg: String): String = root("apt-get update -qq && apt-get install -y $pkg")

    /** Algumas ferramentas (volatility3, frida) só existem via pip no Kali. */
    fun pipInstall(pkg: String): String = root("pip3 install --break-system-packages $pkg")

    fun remove(pkg: String): String = root("apt-get remove -y $pkg")

    fun update(): String = root("apt-get update && apt-get full-upgrade -y")

    fun kexPasswd(): String = shell("kex passwd")

    fun kexStart(): String = shell("kex start")

    fun kexStop(): String = shell("kex stop")

    fun wordlists(): String = root(
        "apt-get install -y wordlists; " +
            "[ -f /usr/share/wordlists/rockyou.txt.gz ] && gunzip -f /usr/share/wordlists/rockyou.txt.gz; " +
            "ls -lh /usr/share/wordlists/"
    )

    fun backup(): String =
        "tar -cJf ~/kali-arm64-backup-\$(date +%Y%m%d-%H%M).tar.xz -C ~ kali-arm64 && " +
            "echo 'Backup criado:' && ls -lh ~/kali-arm64-backup-*.tar.xz | tail -1"

    /** Executa um comando livre digitado pelo usuário e depois abre o shell. */
    fun exec(cmd: String): String = shell("$cmd; exec bash -l")

    /** Abre um shell puro do Termux (fora do Kali). */
    fun termuxShell(): String = "exec bash -l"
}

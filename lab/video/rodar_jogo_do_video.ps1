# O JOGO DE TESTE DA FRENTE DE VÍDEO (17/10/2026): roda um roteiro na instância do vídeo, separada da do desenvolvimento.
#
#   powershell -ExecutionPolicy Bypass -File lab\video\rodar_jogo_do_video.ps1 -Roteiro C:\caminho\roteiro.txt
#
# As regras combinadas com a sessão "Modpack Dev" (docs/video/00-videos.md):
# - tudo na pasta C:\Users\pedro\.devilsden-build-video (a cópia fixa do código em fonte\, a compilação, o run\ com os mundos);
# - o sinal de jogo aberto: a pasta C:\Users\pedro\.devilsden-build\vagas\cliente-video existe enquanto o jogo roda; se a do
#   desenvolvimento (cliente-modpack) estiver lá, este script NÃO abre o jogo (espere e rode de novo);
# - a janela do jogo leva o título marcado (INSTANCIA DO VIDEO), para o dono e o outro agente saberem qual é qual.
#
# -Fonte (21/10/2026, o Trailer 2): a pasta da cópia do código dentro da instância (o padrão é fonte\, a do Reel 01, no 9c6163d1;
#   o Trailer 2 usa fonte-ae607b95\). -VagaVelhaAutorizada: SÓ com a autorização do dono, quando a vaga cliente-modpack ficou para
#   trás (nenhum jogo roda); o script confere que nenhum java da outra instância roda e não apaga a vaga dela.
param(
    [Parameter(Mandatory = $true)][string]$Roteiro,
    [int]$EsperaJanelaS = 150,
    [string]$Fonte = 'fonte',
    [switch]$VagaVelhaAutorizada
)
$ErrorActionPreference = 'Stop'
$base = 'C:\Users\pedro\.devilsden-build-video'
$vagas = 'C:\Users\pedro\.devilsden-build\vagas'
$minha = Join-Path $vagas 'cliente-video'
$dele = Join-Path $vagas 'cliente-modpack'
$mods = Join-Path $base (Join-Path $Fonte 'mods')
if (-not (Test-Path (Join-Path $mods 'gradlew.bat'))) { Write-Output "a cópia não existe: $mods"; exit 1 }
if (Test-Path $dele) {
    $outros = @(Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'" |
        Where-Object { $_.CommandLine -notlike '*.devilsden-build-video*' })
    if (-not $VagaVelhaAutorizada -or $outros.Count -gt 0) {
        Write-Output "PARADO: a vaga cliente-modpack está aberta (o jogo do desenvolvimento roda agora). Espere ele fechar."
        exit 2
    }
    Write-Output "a vaga cliente-modpack ficou para trás (nenhum java roda); seguindo com a autorização do dono"
}
if (-not (Test-Path $Roteiro)) { Write-Output "roteiro não existe: $Roteiro"; exit 1 }
New-Item -ItemType Directory -Force -Path (Join-Path $base 'run') | Out-Null
Copy-Item -Force $Roteiro (Join-Path $base 'run\roteiro.txt')
New-Item -ItemType Directory -Force -Path $minha | Out-Null
$log = Join-Path $base ("rodada-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + ".log")
try {
    $env:DEVILSDEN_BUILD = $base
    $proc = Start-Process -FilePath (Join-Path $mods 'gradlew.bat') -WorkingDirectory $mods `
        -ArgumentList @('--project-cache-dir', (Join-Path $base 'gradle-projeto'), ':dev:runClient') `
        -RedirectStandardOutput $log -RedirectStandardError ($log + '.err') -NoNewWindow -PassThru
    # marca a janela quando ela aparecer
    $fim = (Get-Date).AddSeconds($EsperaJanelaS)
    $marcou = $false
    while (-not $marcou -and (Get-Date) -lt $fim -and -not $proc.HasExited) {
        Start-Sleep -Seconds 4
        $r = powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'marca_janela.ps1')
        if ($r -notlike 'nenhuma*') { Write-Output $r; $marcou = $true }
    }
    $proc.WaitForExit()
    Write-Output "rodada terminada (saída $($proc.ExitCode)); log em $log"
}
finally {
    Remove-Item -Force -Recurse $minha -ErrorAction SilentlyContinue
}

# O JOGO DE TESTE DA FRENTE DE VÍDEO (17/10/2026): roda um roteiro na instância do vídeo, separada da do desenvolvimento.
#
#   powershell -ExecutionPolicy Bypass -File lab\video\rodar_jogo_do_video.ps1 -Roteiro C:\caminho\roteiro.txt
#
# As regras combinadas com a sessão "Modpack Dev" (docs/video/00-videos.md):
# - tudo na pasta C:\Users\pedro\.devilsden-build-video (a cópia fixa do código em fonte\, a compilação, o run\ com os mundos);
# - o sinal de jogo aberto: a pasta C:\Users\pedro\.devilsden-build\vagas\cliente-video existe enquanto o jogo roda; se a do
#   desenvolvimento (cliente-modpack) estiver lá, este script NÃO abre o jogo (espere e rode de novo);
# - a janela do jogo leva o título marcado (INSTANCIA DO VIDEO), para o dono e o outro agente saberem qual é qual.
param(
    [Parameter(Mandatory = $true)][string]$Roteiro,
    [int]$EsperaJanelaS = 150
)
$ErrorActionPreference = 'Stop'
$base = 'C:\Users\pedro\.devilsden-build-video'
$vagas = 'C:\Users\pedro\.devilsden-build\vagas'
$minha = Join-Path $vagas 'cliente-video'
$dele = Join-Path $vagas 'cliente-modpack'
if (Test-Path $dele) {
    Write-Output "PARADO: a vaga cliente-modpack está aberta (o jogo do desenvolvimento roda agora). Espere ele fechar."
    exit 2
}
if (-not (Test-Path $Roteiro)) { Write-Output "roteiro não existe: $Roteiro"; exit 1 }
New-Item -ItemType Directory -Force -Path (Join-Path $base 'run') | Out-Null
Copy-Item -Force $Roteiro (Join-Path $base 'run\roteiro.txt')
New-Item -ItemType Directory -Force -Path $minha | Out-Null
$log = Join-Path $base ("rodada-" + (Get-Date -Format 'yyyyMMdd-HHmmss') + ".log")
try {
    $env:DEVILSDEN_BUILD = $base
    $proc = Start-Process -FilePath (Join-Path $base 'fonte\mods\gradlew.bat') -WorkingDirectory (Join-Path $base 'fonte\mods') `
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

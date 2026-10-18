# Marca a janela do jogo da INSTÂNCIA DO VÍDEO: acha o java cujo comando cita .devilsden-build-video e que tem janela, e troca o
# título dela. Não mexe em nenhum outro processo. Uso: powershell -File marca_janela.ps1
Add-Type @"
using System;
using System.Runtime.InteropServices;
public static class Janela {
    [DllImport("user32.dll", CharSet = CharSet.Unicode)]
    public static extern bool SetWindowText(IntPtr hWnd, string texto);
}
"@
$titulo = "Minecraft - INSTANCIA DO VIDEO (Reel 01) - nao e a do desenvolvimento"
$achados = @()
foreach ($p in Get-CimInstance Win32_Process -Filter "Name='java.exe' OR Name='javaw.exe'") {
    if ($p.CommandLine -notlike "*.devilsden-build-video*") { continue }
    $proc = Get-Process -Id $p.ProcessId -ErrorAction SilentlyContinue
    if ($proc -and $proc.MainWindowHandle -ne [IntPtr]::Zero) {
        [void][Janela]::SetWindowText($proc.MainWindowHandle, $titulo)
        $achados += "PID $($p.ProcessId): '$($proc.MainWindowTitle)' -> '$titulo'"
    }
}
if ($achados.Count -eq 0) { "nenhuma janela do jogo do video ainda" } else { $achados }

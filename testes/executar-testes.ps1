# Autor: Mateus Coelho Cardoso - RA 250855
# Compila as duas versoes e executa as suites de teste, salvando as saidas em evidencias/.
# Uso (PowerShell, na raiz do repositorio):  powershell -ExecutionPolicy Bypass -File .\testes\executar-testes.ps1
# Requisito: JDK 11+ (javac e java no PATH). Nenhuma dependencia externa.

$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent
Set-Location $raiz
# classes compiladas vao para a pasta temporaria, fora do repositorio
$build = Join-Path ([IO.Path]::GetTempPath()) 'caixa-branca-build'

if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force "$build/original", "$build/revisado", evidencias | Out-Null

Write-Host '>> Compilando original/ + testes'
javac -encoding UTF-8 -d "$build/original" original/ProcessadorPedidos.java testes/Verificador.java testes/TestesCaminhos.java testes/TestesEspecificacao.java
if ($LASTEXITCODE -ne 0) { throw 'Falha ao compilar a versao original' }

Write-Host '>> Compilando revisado/ + testes'
javac -encoding UTF-8 -d "$build/revisado" revisado/ProcessadorPedidos.java testes/Verificador.java testes/TestesEspecificacao.java
if ($LASTEXITCODE -ne 0) { throw 'Falha ao compilar a versao revisada' }

function Invoke-Suite($classpath, $classe, $arquivo, $codigoEsperado) {
    $saida = & java -cp $classpath $classe
    $codigo = $LASTEXITCODE
    $saida += "codigo de saida: $codigo (esperado: $codigoEsperado)"
    [IO.File]::WriteAllLines((Join-Path $raiz "evidencias/$arquivo"), [string[]]$saida)
    $saida | ForEach-Object { Write-Host $_ }
    return ($codigo -eq $codigoEsperado)
}

$ok = $true
# 1) caminhos basicos no original: todos devem passar (codigo 0)
$ok = (Invoke-Suite "$build/original" 'TestesCaminhos'      '1-caminhos-original.txt'      0) -and $ok
# 2) especificacao no original: casos E* falham de proposito (codigo 1)
$ok = (Invoke-Suite "$build/original" 'TestesEspecificacao' '2-especificacao-original.txt' 1) -and $ok
# 3) especificacao no revisado: todos devem passar (codigo 0)
$ok = (Invoke-Suite "$build/revisado" 'TestesEspecificacao' '3-especificacao-revisado.txt' 0) -and $ok

if ($ok) { Write-Host '>> RESULTADO GERAL: conforme o esperado' } else { Write-Host '>> RESULTADO GERAL: divergente do esperado'; exit 1 }

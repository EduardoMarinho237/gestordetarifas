$ErrorActionPreference = 'Stop'

$baseUrl = 'http://localhost:8080'
$seedFile = Join-Path $PSScriptRoot 'seeds\seed-complete.json'

function Invoke-CurlJson {
    param(
        [Parameter(Mandatory=$true)][string]$Method,
        [Parameter(Mandatory=$true)][string]$Url,
        [string]$DataFile
    )

    $headersPath = Join-Path $env:TEMP ([Guid]::NewGuid().ToString() + '-headers.txt')
    $bodyPath = Join-Path $env:TEMP ([Guid]::NewGuid().ToString() + '-body.txt')
    try {
        $args = @('-sS','-X',$Method,$Url,'-H','Content-Type: application/json','-D',$headersPath,'-o',$bodyPath,'-w','%{http_code}')
        if ($DataFile) {
            $args += @('--data-binary', "@$DataFile")
        }

        $statusCodeRaw = & curl.exe @args
        if ($LASTEXITCODE -ne 0) {
            throw "curl.exe failed with exit code $LASTEXITCODE"
        }

        $statusCode = [int]$statusCodeRaw
        $headers = Get-Content -Raw -Path $headersPath -ErrorAction SilentlyContinue
        $body = Get-Content -Raw -Path $bodyPath -ErrorAction SilentlyContinue
    } finally {
        Remove-Item -Force $headersPath -ErrorAction SilentlyContinue
        Remove-Item -Force $bodyPath -ErrorAction SilentlyContinue
    }

    $json = $null
    if ($body -and $body.Trim().StartsWith('{')) {
        try { $json = $body | ConvertFrom-Json } catch { $json = $null }
    }

    [PSCustomObject]@{
        StatusCode = $statusCode
        HeadersRaw = $headers
        BodyRaw = $body
        Json = $json
    }
}

Write-Host "=== SEED COMPLETA - POPULACAO CORPORATIVA ===" -ForegroundColor Magenta
Write-Host "Base URL: $baseUrl" -ForegroundColor Gray
Write-Host ""

Write-Host "[1/7] Health Check" -ForegroundColor Cyan
try {
    $health = & curl.exe -sS "$baseUrl/"
    Write-Host "API esta no ar" -ForegroundColor Green
} catch {
    Write-Host "ERRO: API nao esta respondendo em $baseUrl" -ForegroundColor Red
    throw "Abortando seed completa"
}

$seed = Get-Content -Raw -Path $seedFile | ConvertFrom-Json

Write-Host "[2/7] Criando tabelas em lote (passada, vigente, futura)" -ForegroundColor Cyan
$loteTemp = Join-Path $env:TEMP 'lote-tabelas.json'
@{ tabelas = $seed.lote } | ConvertTo-Json -Depth 10 | Out-File -FilePath $loteTemp -Encoding ascii
$loteResponse = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/tabelas-tarifarias/lote" -DataFile $loteTemp
Remove-Item -Force $loteTemp -ErrorAction SilentlyContinue
Write-Host ("STATUS=" + $loteResponse.StatusCode)
if ($loteResponse.StatusCode -ne 201) {
    Write-Host $loteResponse.BodyRaw
    throw "Expected 201 creating tabelas em lote, got $($loteResponse.StatusCode)"
}
Write-Host "Tabelas em lote criadas com sucesso" -ForegroundColor Green

# Capturar UUIDs para uso posterior
$uuidVigente = $null
$uuidPassada = $null
$uuidFutura = $null
if ($loteResponse.Json -and $loteResponse.Json.data) {
    foreach ($tabela in $loteResponse.Json.data) {
        if ($tabela.nome -like "*2026*") { $uuidVigente = $tabela.uuid }
        elseif ($tabela.nome -like "*2025*" -or $tabela.nome -like "*Passada*") { $uuidPassada = $tabela.uuid }
        elseif ($tabela.nome -like "*2027*" -or $tabela.nome -like "*Futura*") { $uuidFutura = $tabela.uuid }
    }
}
Write-Host "UUIDs capturados: Vigente=$uuidVigente, Passada=$uuidPassada, Futura=$uuidFutura" -ForegroundColor Gray

Write-Host "[3/7] Fechando vigencia da tabela futura (PATCH)" -ForegroundColor Cyan
if ($uuidFutura) {
    $patchFuturaJson = @{ vigenciaFim = "2029-12-31" } | ConvertTo-Json
    $patchFuturaTemp = Join-Path $env:TEMP 'patch-futura.json'
    $patchFuturaJson | Out-File -FilePath $patchFuturaTemp -Encoding ascii
    $patchFuturaResponse = Invoke-CurlJson -Method 'PATCH' -Url "$baseUrl/api/tabelas-tarifarias/$uuidFutura" -DataFile $patchFuturaTemp
    Remove-Item -Force $patchFuturaTemp -ErrorAction SilentlyContinue
    Write-Host ("PATCH FUTURA STATUS=" + $patchFuturaResponse.StatusCode)
    if ($patchFuturaResponse.StatusCode -ne 200) {
        Write-Host $patchFuturaResponse.BodyRaw
        throw "Expected 200 patching tabela futura, got $($patchFuturaResponse.StatusCode)"
    }
    Write-Host "Tabela futura fechada com sucesso (vigenciaFim=2029-12-31)" -ForegroundColor Green
} else {
    Write-Host "WARN: UUID da tabela futura nao capturado, pulando PATCH" -ForegroundColor Yellow
}

Write-Host "[4/7] Criando tabela individual" -ForegroundColor Cyan
$individualTemp = Join-Path $env:TEMP 'tabela-individual.json'
$seed.individual | ConvertTo-Json -Depth 10 | Out-File -FilePath $individualTemp -Encoding ascii
$individualResponse = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/tabelas-tarifarias" -DataFile $individualTemp
Remove-Item -Force $individualTemp -ErrorAction SilentlyContinue
Write-Host ("STATUS=" + $individualResponse.StatusCode)
if ($individualResponse.StatusCode -ne 201) {
    Write-Host $individualResponse.BodyRaw
    throw "Expected 201 creating tabela individual, got $($individualResponse.StatusCode)"
}
Write-Host "Tabela individual criada com sucesso" -ForegroundColor Green

Write-Host "[4/7] Realizando calculos individuais" -ForegroundColor Cyan
foreach ($calc in $seed.calculos) {
    $calcJson = $calc | ConvertTo-Json
    $calcTemp = Join-Path $env:TEMP ('calc-' + $calc.categoria.ToLower() + '.json')
    $calcJson | Out-File -FilePath $calcTemp -Encoding ascii
    $calcResponse = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/calculos" -DataFile $calcTemp
    Remove-Item -Force $calcTemp -ErrorAction SilentlyContinue
    Write-Host ($calc.categoria + "(" + $calc.consumo + ") STATUS=" + $calcResponse.StatusCode)
    if ($calcResponse.StatusCode -ne 200) {
        Write-Host $calcResponse.BodyRaw
        throw "Expected 200 calculating $($calc.categoria) $($calc.consumo), got $($calcResponse.StatusCode)"
    }
    $calcData = $calcResponse.Json.data
    Write-Host ($calc.categoria + "(" + $calc.consumo + ") valorTotal=" + $calcData.valorTotal) -ForegroundColor Gray
}

Write-Host "[5/7] Realizando calculo em lote (4 categorias)" -ForegroundColor Cyan
$categorias = @("COMERCIAL","INDUSTRIAL","PARTICULAR","PUBLICO")
foreach ($cat in $categorias) {
    $loteCalcJson = @{ calculos = $seed.loteCalculos } | ConvertTo-Json -Depth 10
    $loteCalcTemp = Join-Path $env:TEMP ('lote-calculos-' + $cat.ToLower() + '.json')
    $loteCalcJson | Out-File -FilePath $loteCalcTemp -Encoding ascii
    $loteCalcResponse = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/calculos/$cat/lote" -DataFile $loteCalcTemp
    Remove-Item -Force $loteCalcTemp -ErrorAction SilentlyContinue
    Write-Host ("LOTE " + $cat.ToUpper() + " STATUS=" + $loteCalcResponse.StatusCode)
    if ($loteCalcResponse.StatusCode -ne 200) {
        Write-Host $loteCalcResponse.BodyRaw
        throw "Expected 200 calculating lote $cat, got $($loteCalcResponse.StatusCode)"
    }
}
Write-Host "Calculo em lote realizado com sucesso nas 4 categorias" -ForegroundColor Green

Write-Host "[6/7] Simulando calculos com tabelas nao vigentes" -ForegroundColor Cyan

# Listar tabelas passadas para obter UUIDs corretos
$passadasResponse = Invoke-CurlJson -Method 'GET' -Url "$baseUrl/api/tabelas-tarifarias/passadas"
if ($passadasResponse.StatusCode -ne 200) {
    Write-Host "ERRO: Nao foi possivel listar tabelas passadas" -ForegroundColor Red
    throw "Failed to list passadas tables"
}
if ($passadasResponse.Json -and $passadasResponse.Json.data) {
    foreach ($tabela in $passadasResponse.Json.data) {
        if ($tabela.nome -like "*2025*" -or $tabela.nome -like "*Passada*") {
            $uuidPassada = $tabela.uuid
            break
        }
    }
}
Write-Host "UUIDs atualizados: Passada=$uuidPassada, Futura=$uuidFutura" -ForegroundColor Gray

if ($uuidPassada) {
    $simPassadaJson = $seed.simulacoes.passada | ConvertTo-Json
    $simPassadaTemp = Join-Path $env:TEMP 'sim-passada.json'
    $simPassadaJson | Out-File -FilePath $simPassadaTemp -Encoding ascii
    $simPassada = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/calculos/$uuidPassada/simular" -DataFile $simPassadaTemp
    Remove-Item -Force $simPassadaTemp -ErrorAction SilentlyContinue
    Write-Host ("SIMULAR PASSADA ($uuidPassada) STATUS=" + $simPassada.StatusCode)
    if ($simPassada.StatusCode -ne 200) {
        Write-Host $simPassada.BodyRaw
        throw "Expected 200 simulating passada, got $($simPassada.StatusCode)"
    }
    Write-Host "Simulacao com tabela passada OK" -ForegroundColor Green
} else {
    Write-Host "WARN: Nenhuma tabela passada encontrada para simulacao" -ForegroundColor Yellow
}

if ($uuidFutura) {
    $simFuturaJson = $seed.simulacoes.futura | ConvertTo-Json
    $simFuturaTemp = Join-Path $env:TEMP 'sim-futura.json'
    $simFuturaJson | Out-File -FilePath $simFuturaTemp -Encoding ascii
    $simFutura = Invoke-CurlJson -Method 'POST' -Url "$baseUrl/api/calculos/$uuidFutura/simular" -DataFile $simFuturaTemp
    Remove-Item -Force $simFuturaTemp -ErrorAction SilentlyContinue
    Write-Host ("SIMULAR FUTURA ($uuidFutura) STATUS=" + $simFutura.StatusCode)
    if ($simFutura.StatusCode -ne 200) {
        Write-Host $simFutura.BodyRaw
        throw "Expected 200 simulating futura, got $($simFutura.StatusCode)"
    }
    Write-Host "Simulacao com tabela futura OK" -ForegroundColor Green
}

Write-Host "[7/7] Verificando historico de calculos" -ForegroundColor Cyan
$historico = Invoke-CurlJson -Method 'GET' -Url "$baseUrl/api/calculos?offset=0&limit=20"
Write-Host ("STATUS=" + $historico.StatusCode)
if ($historico.StatusCode -ne 200) {
    Write-Host $historico.BodyRaw
    throw "Expected 200 listing historico, got $($historico.StatusCode)"
}
if ($historico.Json -and $historico.Json.data) {
    Write-Host ("Historico: $($historico.Json.data.Count) calculos registrados") -ForegroundColor Gray
} else {
    Write-Host "Historico: 0 calculos registrados" -ForegroundColor Yellow
}

Write-Host "[7/7] Verificando historico final (paginacao)" -ForegroundColor Cyan
$historicoFinal = Invoke-CurlJson -Method 'GET' -Url "$baseUrl/api/calculos?offset=5&limit=5"
Write-Host ("STATUS=" + $historicoFinal.StatusCode)
if ($historicoFinal.StatusCode -ne 200) {
    Write-Host $historicoFinal.BodyRaw
    throw "Expected 200 listing final historico, got $($historicoFinal.StatusCode)"
}
if ($historicoFinal.Json -and $historicoFinal.Json.data) {
    Write-Host ("Historico (offset=5, limit=5): $($historicoFinal.Json.data.Count) calculos") -ForegroundColor Gray
    $totalCalculos = if ($historicoFinal.Json.pagination -and $historicoFinal.Json.pagination.total) { $historicoFinal.Json.pagination.total } else { "N/A" }
    Write-Host ("Total de calculos registrados no sistema: $totalCalculos") -ForegroundColor Gray
} else {
    Write-Host "Historico: 0 calculos registrados" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=== SEED COMPLETA CONCLUIDA COM SUCESSO ===" -ForegroundColor Green
Write-Host "Banco populado com:" -ForegroundColor Gray
Write-Host "- 3 tabelas em lote (passada, vigente, futura)" -ForegroundColor Gray
Write-Host "- 1 tabela individual" -ForegroundColor Gray
Write-Host "- Calculos individuais e em lote" -ForegroundColor Gray
Write-Host "- Simulacoes com tabelas nao vigentes" -ForegroundColor Gray
Write-Host "- Historico de calculos disponivel" -ForegroundColor Gray
Write-Host ""
Write-Host "Use os UUIDs capturados para consultas especificas:" -ForegroundColor Cyan
Write-Host "- Vigente: $uuidVigente" -ForegroundColor White
Write-Host "- Passada: $uuidPassada" -ForegroundColor White
Write-Host "- Futura: $uuidFutura" -ForegroundColor White

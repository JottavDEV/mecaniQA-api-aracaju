param([string]$BaseUrl = 'http://localhost:8080/api')
$ErrorActionPreference = 'Stop'
$passed = 0
function Call-Api($method, $path, $expected, $body = $null) {
    $params = @{ Method = $method; Uri = "$BaseUrl$path"; UseBasicParsing = $true; ErrorAction = 'Stop' }
    if ($null -ne $body) { $params.ContentType = 'application/json'; $params.Body = ($body | ConvertTo-Json -Depth 10 -Compress) }
    $response = $null
    try { $response = Invoke-WebRequest @params; $status = [int]$response.StatusCode }
    catch { if ($null -eq $_.Exception.Response) { throw }; $status = [int]$_.Exception.Response.StatusCode }
    if ($status -ne $expected) { throw "$method $path : esperado $expected, recebido $status" }
    $script:passed++
    Write-Host "OK $method $path -> $status"
    if ($null -ne $response -and $response.Content -and $status -ne 204) { return ($response.Content | ConvertFrom-Json) }
}
function Assert-True($condition, $message) { if (-not $condition) { throw $message } }
$sku = $null; $sid = $null; $os = $null; $pedido = $null
$peca = @{ nome='Peca OAT4 teste'; codigobarras=7891000100099; fornecedor='Teste'; quantidade=5; precoCusto=10.50; precoVenda=20.00; categoriaPeca='MOTOR' }
$servico = @{ nomeServico='Servico OAT4 teste'; descricaoServico='Teste de migracao'; tempoEstimadoMinutos=30; custoTabelado=50.00 }
try {
    $p = Call-Api POST '/pecas' 201 $peca; $sku = $p.codigoSKU
    Assert-True ($sku -gt 0) 'SKU nao gerado'
    $s = Call-Api POST '/servicos' 201 $servico; $sid = $s.codigoServico
    Assert-True ($sid -gt 0) 'Codigo de servico nao gerado'
    $null = Call-Api GET '/pecas' 200
    $null = Call-Api GET '/servicos' 200
    $null = Call-Api GET "/pecas/$sku" 200
    $null = Call-Api GET "/servicos/$sid" 200
    $peca.quantidade = 8; $p = Call-Api PUT "/pecas/$sku" 200 $peca
    Assert-True ($p.quantidade -eq 8) 'Atualizacao de peca nao retornou quantidade correta'
    $servico.custoTabelado = 60.00; $s = Call-Api PUT "/servicos/$sid" 200 $servico
    Assert-True ($s.custoTabelado -eq 60) 'Atualizacao de servico incorreta'
    $o = Call-Api POST '/ordens-servico' 201 @{ clienteNome='Cliente OAT4'; veiculo='Veiculo teste'; descricaoProblema='Teste'; codigosServicos=@($sid) }; $os = $o.codigoOS
    Assert-True ($os -gt 0 -and $o.status -eq 'ABERTO' -and $o.valorTotal -eq 60) 'OS criada com dados incorretos'
    $null = Call-Api GET '/ordens-servico' 200
    $o = Call-Api GET "/ordens-servico/$os" 200
    Assert-True ($o.servicos.Count -eq 1 -and $o.valorTotal -eq 60) 'Associacao da OS nao persistiu'
    $o = Call-Api PATCH "/ordens-servico/$os/status" 200 @{status='EM_EXECUCAO'}
    Assert-True ($o.status -eq 'EM_EXECUCAO') 'Status da OS incorreto'
    $d = Call-Api POST '/pedidos-pecas' 201 @{itens=@(@{codigoSKU=$sku;quantidade=2})}; $pedido = $d.codigoPedido
    Assert-True ($pedido -gt 0 -and $d.valorTotal -eq 40 -and $d.status -eq 'ORCANDO') 'Pedido criado incorretamente'
    $null = Call-Api GET '/pedidos-pecas' 200
    $d = Call-Api GET "/pedidos-pecas/$pedido" 200
    Assert-True ($d.itens.Count -eq 1) 'Item nao persistiu'
    $d = Call-Api POST "/pedidos-pecas/$pedido/itens" 200 @{codigoSKU=$sku;quantidade=1}
    Assert-True ($d.itens.Count -eq 2 -and $d.valorTotal -eq 60) 'Adicao de item incorreta'
    $d = Call-Api PATCH "/pedidos-pecas/$pedido/status" 200 @{status='ENTREGUE'}
    Assert-True ($d.status -eq 'ENTREGUE') 'Status do pedido incorreto'
    $null = Call-Api DELETE "/pecas/$sku" 400
    $null = Call-Api DELETE "/servicos/$sid" 400
    $null = Call-Api POST '/ordens-servico' 400 @{clienteNome='Teste';veiculo='Teste';descricaoProblema='Teste';codigosServicos=@(-1)}
    $null = Call-Api POST '/pedidos-pecas' 400 @{itens=@(@{codigoSKU=$sku;quantidade=1},@{codigoSKU=-1;quantidade=1})}
    $null = Call-Api PATCH "/pedidos-pecas/$pedido/status" 400 @{status='INVALIDO'}
    $null = Call-Api DELETE "/pedidos-pecas/$pedido" 204
    $null = Call-Api GET "/pedidos-pecas/$pedido" 404; $pedido = $null
    $null = Call-Api DELETE "/ordens-servico/$os" 204
    $null = Call-Api GET "/ordens-servico/$os" 404; $os = $null
    $null = Call-Api DELETE "/pecas/$sku" 204
    $null = Call-Api GET "/pecas/$sku" 404; $sku = $null
    $null = Call-Api DELETE "/servicos/$sid" 204
    $null = Call-Api GET "/servicos/$sid" 404; $sid = $null
    Write-Host "$passed verificacoes HTTP passaram."
} finally {
    foreach ($path in @($(if ($pedido) {"/pedidos-pecas/$pedido"}),$(if ($os) {"/ordens-servico/$os"}),$(if ($sku) {"/pecas/$sku"}),$(if ($sid) {"/servicos/$sid"}))) {
        if ($path) { try { $null = Invoke-WebRequest -Uri "$BaseUrl$path" -Method DELETE -UseBasicParsing -ErrorAction Stop } catch { Write-Warning "Limpeza manual necessaria: $path" } }
    }
}

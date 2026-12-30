# security-check.ps1
# Valida o staging antes do commit (pre-commit hook via Lefthook).
# Derivado de .opencode/constitution/CHECKLIST.md — nao duplicar regras aqui por vontade própria;
# se alguma regra mecânica novas existir no constitution, atualize também este script.
#
# Bloqueia (exit 1): segredos, arquivos sensíveis, padrões proibidos de código.
# Avisa (continua): padrões suspeitos / recomendações.

$ErrorActionPreference = 'Stop'

$stagedFiles = @(git diff --cached --name-only --diff-filter=ACM | Where-Object { $_ })
if ($stagedFiles.Count -eq 0) {
    Write-Host "[security-check] Nenhum arquivo staged. OK."
    exit 0
}

Write-Host "[security-check] Validando $($stagedFiles.Count) arquivo(s) staged..."
$failures  = [System.Collections.Generic.List[string]]::new()
$warnings  = [System.Collections.Generic.List[string]]::new()

# ---------------------------------------------------------------------------
# 1. Arquivos sensíveis proibidos no commit
# ---------------------------------------------------------------------------
$sensitivePatterns = @(
    '\.pem$',
    '\.key$',
    '\.p12$',
    '\.jks$',
    '(^|/)\.env\.local$',
    '(^|/)\.env\.prod$',
    '(^|/)\.env$',
    'application-secrets\..*$',
    'application-local\..*$'
)

foreach ($file in $stagedFiles) {
    foreach ($pattern in $sensitivePatterns) {
        if ($file -match $pattern) {
            $failures.Add("Arquivo sensivel proibido no commit: $file")
        }
    }
}

# ---------------------------------------------------------------------------
# 2. Segredos no conteúdo das linhas adicionadas (+)
# ---------------------------------------------------------------------------
$secretPatterns = @(
    'password\s*=\s*["''][^"'']+'          # password = "xxx"
    'pass(?:word)?\s*:\s*["''][^"'']+',
    'postgres(?:ql)?://[^:\s]+:[^@\s]+@',  # URL de conexão com credencnciais
    'jdbc:[a-z0-9]+://[^:\s]+:[^@\s]+@',
    'amqp://[^:\s]+:[^@\s]+@',
    'redis://[^:\s]+:[^@\s]+@',
    'sk-[A-Za-z0-9-]{20,}',                # OpenAI (sk-proj-...) / Anthropic keys
    'AKIA[0-9A-Z]{16}',                    # AWS Access Key
    'gh[pousr]_[A-Za-z0-9]{20,}',          # GitHub tokens (pat, oauth...)
    'xox[baprs]-[A-Za-z0-9-]{10,}',        # Slack tokens
    'BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY',  # chaves privadas
    'api[_-]?key\s*[:=]\s*["''][^"'']+',
    'secret(?:_\w+)?\s*[:=]\s*["''][^"'']+',
    'token\s*[:=]\s*["''][A-Za-z0-9._-]{16,}',
    'Authorization:\s*[''"]?Bearer\s+\S+'
)

$addedLines = git diff --cached --diff-filter=ACM | ForEach-Object {
    if ($_ -match '^\+') { $_ } # só linhas adicionadas
}

foreach ($line in $addedLines) {
    # ignora linhas de diff (+++ / ---), que podem "parecer" sensíveis
    if ($line -match '^\+\+\+|^---') { continue }

    # Header de context (linha de nome de arquivo no diff) também ignora
    if ($line -match '^\+\+\+') { continue }

    foreach ($pattern in $secretPatterns) {
        if ($line -match $pattern) {
            $sanitized = $line -replace '(?i)(password|secret|token|api[_-]?key)\s*[:=]\s*([''"])[^"'']*', '$1=$2[REDACTED]$2'
            $failures.Add("Possivel segredo em linha adicionada: $($sanitized.Trim())")
            break
        }
    }
}

# ---------------------------------------------------------------------------
# 3. Padrões de código (Java)
# ---------------------------------------------------------------------------
$lombokImports = @()
$domainEntity   = @()
$transactional  = @()

foreach ($file in $stagedFiles) {
    if ($file -notmatch '\.java$') { continue }

    $isDomainFile = $file -match '/domain/'

    # Linhas adicionadas no arquivo
    $fileAdded = git diff --cached -- $file | ForEach-Object {
        if ($_ -match '^\+' -and $_ -notmatch '^\+\+\+') { $_ }
    }

    foreach ($line in $fileAdded) {
        if ($line -match 'import\s+lombok') {
            $failures.Add("Lombok proibido (constitution): $file -> $($line.Trim())")
        }
        if ($isDomainFile -and $line -match '@Entity|@Table|javax\.persistence|jakarta\.persistence') {
            $failures.Add("Domain layer nao pode ter persistencia (constitution): $file -> $($line.Trim())")
        }
        if ($line -match '@Transactional') {
            $warnings.Add("Revisar uso de @Transactional (Code Standards): $file -> $($line.Trim())")
        }
    }
}

# ---------------------------------------------------------------------------
# 4. Resultado
# ---------------------------------------------------------------------------
if ($warnings.Count -gt 0) {
    Write-Host ""
    Write-Host "[security-check] AVISOS:" -ForegroundColor Yellow
    $warnings | ForEach-Object { Write-Host "  - $_" -ForegroundColor Yellow }
}

if ($failures.Count -gt 0) {
    Write-Host ""
    Write-Host "[security-check] BLOQUEADO:" -ForegroundColor Red
    $failures | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    Write-Host ""
    Write-Host "[security-check] Commit cancelado. Corrija e tente novamente." -ForegroundColor Red
    exit 1
}

Write-Host "[security-check] OK — staging aprovado."
exit 0
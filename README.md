# Transfer Engine

## Objetivo

Construir um motor de transferências financeiras para explorar conceitos de:

- Concorrência
- ACID
- Idempotência
- SQL
- Arquitetura
- Testes de integração

## Escopo MVP

- Transferência entre contas
- Histórico de movimentações
- Idempotência
- Concorrência
- REST API

## Fora do escopo

- Pix
- Reserva de saldo
- Kafka
- Redis
- Kubernetes

## Desenvolvimento

### Pre-commit hook (Lefthook + scripts/security-check.ps1)

O repositório usa [Lefthook](https://lefthook.dev) para validar segurança e padrões
automaticamente antes de cada commit. O hook `scripts/security-check.ps1`:

- Bloqueia arquivos sensíveis (`*.pem`, `*.key`, `.env`, etc.)
- Bloqueia segredos hardcoded detectados no diff (API keys, senhas, tokens)
- Bloqueia uso de Lombok
- Bloqueia persistência/Spring na camada domain

Instalação (uma vez por clone, Windows PowerShell):

```powershell
winget install evilmartians.lefthook   # ou: scoop install lefthook
lefthook install
```

O `security-check.ps1` também pode ser executado manualmente em qualquer momento.
Em caso de bloqueio legítimo (ex.: commit que documenta um exemplo de segredo),
converse com os agents/tech lead antes de usar `git commit --no-verify` conscientemente.
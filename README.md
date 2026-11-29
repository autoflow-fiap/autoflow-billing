# autoflow-billing
Microsserviço dono de orçamentos, versões, decisões, pagamentos, tokens públicos e documentos financeiros.

## Ownership

- Recebe dados mínimos de OS/cliente por contrato; não consulta o banco do OS Service.
- Mantém pagamentos com estados `PENDENTE`, `CONFIRMADO`, `RECUSADO` e `ERRO`.
- Usa chave de idempotência em cobranças e publica resultados por outbox.
- Consome `autoflow-billing-commands` e publica eventos em `autoflow-orchestrator-events`.

## Local

Use PostgreSQL separado em `autoflow_billing` e a porta 8083 no Docker Compose.

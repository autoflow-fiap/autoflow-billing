# autoflow-billing
Microsserviço dono de orçamentos, versões, decisões, pagamentos, tokens públicos e documentos financeiros.

## Ownership

- Recebe dados mínimos de OS/cliente por contrato; não consulta o banco do OS Service.
- Mantém pagamentos com estados `PENDENTE`, `CONFIRMADO`, `RECUSADO` e `ERRO`.
- Usa chave de idempotência em cobranças e publica resultados por outbox.
- Consome `autoflow-billing-commands` e publica eventos em `autoflow-orchestrator-events`.

## Local

Use PostgreSQL separado em `autoflow_billing` e a porta 8083 no Docker Compose.

## Fase 5 implementada

- Fechamento concorrente por `closureId` com resultados `CONFIRMED`, `CONFLICTED` e `DEFERRED`.
- Obrigação única por OS e tentativa de pagamento com chave estável.
- Estados financeiros `PENDENTE`, `DESCONHECIDO`, `CONFIRMED` e `DECLINED`.
- Reconciliação explícita da mesma tentativa.
- Gateway `MercadoPagoGateway` com implementação simulada no próprio Billing (`SimulatedMercadoPagoGateway`), sem serviço externo: reproduz `POST /v1/payments` e devolve a resposta no formato da API do Mercado Pago. Nesta entrega, aprovação, recusa, pendência e resultado desconhecido são simulados; não há chamadas externas, credenciais reais ou checkout real. Pendência/desconhecido exigem reconciliação pela tentativa original, e a entrega reparada só avança após confirmação.
- Outbox/Inbox local de Billing e publicador/consumidor SQS configuráveis.
- Endpoint autoritativo `GET /billing/ordens-servico/{ordemServicoId}/situacao-financeira`.

locals {
  sqs_base_url = "https://sqs.${var.region_default}.amazonaws.com/${data.aws_caller_identity.current.account_id}"
  sqs_config = var.enable_sqs_messaging ? {
    SQS_CONSUMER_ENABLED       = "true"
    SQS_PUBLISHER_ENABLED      = "true"
    SQS_BILLING_COMMANDS_URL   = "${local.sqs_base_url}/${var.sqs_billing_commands_queue}"
    SQS_ATENDIMENTO_EVENTS_URL = "${local.sqs_base_url}/${var.sqs_atendimento_events_queue}"
    AWS_REGION                 = var.region_default
  } : {}
  base_config = yamldecode(templatefile("${path.module}/../k8s/billing-configmap.yaml", {
    rds_address = data.terraform_remote_state.database.outputs.postgres_endpoint
  }))
  application_config = merge({
    DEPLOYMENT_ENVIRONMENT                         = var.deployment_environment
    NEW_RELIC_LABELS                               = "environment:${var.deployment_environment}"
    SPRING_APPLICATION_NAME                        = "autoflow-billing"
    APP_OBSERVABILITY_HTTP_REQUEST_LOGGING_ENABLED = tostring(var.enable_http_request_logging)
  }, local.sqs_config)
}

resource "kubectl_manifest" "billing_config" {
  yaml_body = yamlencode(merge(local.base_config, {
    data = merge(local.base_config.data, local.application_config)
  }))

  depends_on = [kubectl_manifest.billing_service]
}

removed {
  from = kubectl_manifest.billing_secrets

  lifecycle {
    destroy = false
  }
}

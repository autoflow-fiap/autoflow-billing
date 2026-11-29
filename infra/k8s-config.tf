locals {
  base_config = yamldecode(templatefile("${path.module}/../k8s/billing-configmap.yaml", {
    rds_address = data.terraform_remote_state.database.outputs.postgres_endpoint
  }))
  application_config = {
    DEPLOYMENT_ENVIRONMENT                         = var.deployment_environment
    NEW_RELIC_LABELS                               = "environment:${var.deployment_environment}"
    SPRING_APPLICATION_NAME                        = "autoflow-billing"
    APP_OBSERVABILITY_HTTP_REQUEST_LOGGING_ENABLED = tostring(var.enable_http_request_logging)
  }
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

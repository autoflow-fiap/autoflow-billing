resource "kubectl_manifest" "billing_deployment" {
  yaml_body = templatefile("${path.module}/../k8s/billing-deployment.yaml", {
    dockerhub_username      = var.dockerhub_username
    image_tag               = var.billing_image_tag
    application_config_hash = sha256(jsonencode(local.application_config))
    newrelic_apm_required   = var.enable_newrelic_apm
  })
  # As réplicas passam a ser controladas pelo HPA após a criação do Deployment.
  ignore_fields = ["spec.replicas"]
  depends_on    = [kubectl_manifest.billing_config]
}

resource "kubectl_manifest" "billing_hpa" {
  yaml_body  = file("${path.module}/../k8s/hpa.yaml")
  depends_on = [kubectl_manifest.billing_deployment]
}

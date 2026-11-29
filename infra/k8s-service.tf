resource "kubectl_manifest" "billing_service" {
  yaml_body = file("${path.module}/../k8s/billing-service-internal.yaml")
}


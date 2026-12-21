resource "kubectl_manifest" "billing_service" {
  yaml_body = file("${path.module}/../k8s/billing-service-internal.yaml")
}

# NodePort alcançado pelo ALB interno do API Gateway (autoflow-infra, listener 8082).
resource "kubectl_manifest" "billing_gateway_nodeport" {
  yaml_body = file("${path.module}/../k8s/billing-service-gateway.yaml")
}


resource "time_sleep" "wait_seconds" {
  depends_on = [
    kubectl_manifest.billing_service
  ]
  create_duration = "120s"
}
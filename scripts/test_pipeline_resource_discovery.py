import unittest
from unittest.mock import patch

import pipeline_resource_discovery as discovery


class DiscoverClusterTests(unittest.TestCase):
    @patch.object(discovery, "run_aws_json", return_value={"clusters": ["eks-autoflow-production"]})
    @patch.object(discovery.subprocess, "run")
    def test_discovers_only_the_expected_eks_cluster(self, run, run_aws_json):
        run.return_value.stdout = "us-east-1\n"

        cluster = discovery.discover_resources("production", "us-east-1")

        self.assertEqual(cluster, "eks-autoflow-production")
        run_aws_json.assert_called_once_with("eks", "list-clusters", "--region", "us-east-1")
        self.assertEqual(
            run.call_args.args[0],
            [
                "aws",
                "ec2",
                "describe-availability-zones",
                "--region",
                "us-east-1",
                "--query",
                "AvailabilityZones[0].RegionName",
                "--output",
                "text",
            ],
        )

    @patch.object(discovery, "run_aws_json", return_value={"clusters": ["eks-autoflow"]})
    @patch.object(discovery.subprocess, "run")
    def test_rejects_an_environment_without_its_expected_cluster(self, run, run_aws_json):
        run.return_value.stdout = "us-east-1\n"

        with self.assertRaises(discovery.DiscoveryError):
            discovery.discover_resources("production", "us-east-1")

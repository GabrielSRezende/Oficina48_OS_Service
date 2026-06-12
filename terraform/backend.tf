terraform {
  backend "s3" {
    bucket         = "oficina48-terraform-state-993263774593"
    key            = "oficina48/api-gateway/terraform.tfstate"
    region         = "us-east-1"
    dynamodb_table = "oficina48-terraform-locks"
    encrypt        = true
  }
}
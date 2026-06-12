variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "project_name" {
  type    = string
  default = "oficina48-lab"
}

variable "lb_url" {
  type        = string
  description = "URL do LoadBalancer interno do EKS"
}

variable "vpc_id" {
  type        = string
  description = "VPC ID - vem do state do infra-kubernetes"
}

variable "private_subnet_ids" {
  type        = list(string)
  description = "Subnets privadas - vem do state do infra-kubernetes"
}
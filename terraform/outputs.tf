output "api_gateway_url" {
  value       = aws_apigatewayv2_stage.prod.invoke_url
  description = "URL publica do API Gateway"
}
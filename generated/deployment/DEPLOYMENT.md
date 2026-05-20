# Product Catalog Platform Deployment Document

## Table of Contents
1. [Local Build Instructions](#local-build-instructions)
2. [Local Run Instructions](#local-run-instructions)
3. [Gradle Build Commands](#gradle-build-commands)
4. [Docker Build Instructions](#docker-build-instructions)
5. [Docker Run Instructions](#docker-run-instructions)
6. [Kubernetes Deployment Steps](#kubernetes-deployment-steps)
7. [EKS Deployment Steps](#eks-deployment-steps)
8. [Environment Variables](#environment-variables)
9. [Scaling Strategy](#scaling-strategy)
10. [Monitoring & Logging](#monitoring--logging)
11. [Health Checks](#health-checks)
12. [CI/CD Recommendations](#cicd-recommendations)
13. [Security Best Practices](#security-best-practices)
14. [Future Enhancements](#future-enhancements)
15. [Terraform Infrastructure Setup](#terraform-infrastructure-setup)
16. [Terraform Deployment Steps](#terraform-deployment-steps)
17. [Infrastructure Provisioning Commands](#infrastructure-provisioning-commands)

---

## Local Build Instructions

To build the Spring Boot microservice locally, follow these steps:

1. Ensure you have JDK 11 or higher installed.
2. Clone the repository:
    sh
    git clone https://github.com/your-repo/product-catalog-platform.git
    cd product-catalog-platform
    
3. Build the project using Gradle:
    sh
   ./gradlew build
    

## Local Run Instructions

To run the Spring Boot microservice locally, follow these steps:

1. Start the PostgreSQL database.
2. Run the microservice:
    sh
   ./gradlew bootRun
    

## Gradle Build Commands

- **Build the project**:
    sh
   ./gradlew build
    
- **Build with tests**:
    sh
   ./gradlew test
    
- **Build and run tests**:
    sh
   ./gradlew build test
    

## Docker Build Instructions

To build the Docker image for the microservice, follow these steps:

1. Build the Docker image:
    sh
    docker build -t product-catalog-platform:latest.
    

## Docker Run Instructions

To run the Docker container for the microservice, follow these steps:

1. Run the Docker container:
    sh
    docker run -d -p 8080:8080 --name product-catalog-platform product-catalog-platform:latest
    

## Kubernetes Deployment Steps

1. Create a Kubernetes namespace:
    sh
    kubectl create namespace product-catalog
    
2. Apply the Kubernetes deployment and service YAML files:
    sh
    kubectl apply -f k8s/
    

## EKS Deployment Steps

1. Create an EKS cluster using the AWS Management Console or CLI.
2. Configure `kubectl` to use the EKS cluster:
    sh
    aws eks update-kubeconfig --name your-cluster-name --region your-region
    
3. Apply the Kubernetes deployment and service YAML files:
    sh
    kubectl apply -f k8s/
    

## Environment Variables

- `SPRING_DATASOURCE_URL`: PostgreSQL connection URL
- `SPRING_DATASOURCE_USERNAME`: PostgreSQL username
- `SPRING_DATASOURCE_PASSWORD`: PostgreSQL password
- `PRODUCT_CATALOG_API_PORT`: Port for the microservice

## Scaling Strategy

- Use Kubernetes Horizontal Pod Autoscaler (HPA) to scale the microservice based on CPU/memory usage.
- Example HPA configuration:
    yaml
    apiVersion: autoscaling/v2beta2
    kind: HorizontalPodAutoscaler
    metadata:
      name: product-catalog-hpa
    spec:
      scaleTargetRef:
        apiVersion: apps/v1
        kind: Deployment
        name: product-catalog
      minReplicas: 1
      maxReplicas: 10
      metrics:
      - type: Resource
        resource:
          name: cpu
          target:
            type: Utilization
            averageUtilization: 50
    

## Monitoring & Logging

- Use Prometheus for monitoring and Grafana for visualization.
- Use ELK Stack (Elasticsearch, Logstash, Kibana) for centralized logging.

## Health Checks

- Implement Spring Boot Actuator for health checks.
- Example health check endpoint:
    sh
    curl http://localhost:8080/actuator/health
    

## CI/CD Recommendations

- Use Jenkins or GitHub Actions for CI/CD pipelines.
- Automate testing and deployment processes.

## Security Best Practices

- Use HTTPS for all communications.
- Secure database connections with SSL.
- Implement OAuth2/OpenID Connect for authentication.

## Future Enhancements

- Add caching layer using Redis.
- Implement API rate limiting.
- Add support for multiple languages and currencies.

## Terraform Infrastructure Setup

1. Create a `terraform` directory with the following files:
    - `main.tf`
    - `variables.tf`
    - `outputs.tf`

## Terraform Deployment Steps

1. Initialize Terraform:
    sh
    terraform init
    
2. Apply the Terraform configuration:
    sh
    terraform apply
    

## Infrastructure Provisioning Commands

- **Initialize Terraform**:
    sh
    terraform init
    
- **Apply Terraform configuration**:
    sh
    terraform apply
    
- **Destroy Terraform resources**:
    sh
    terraform destroy
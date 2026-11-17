# Kubernetes (k8s) Deployment Readiness

This directory is designated for Kubernetes manifests for Phase 2:

- `mysql-deployment.yaml`: MySQL 8.0 StatefulSet / Deployment + Service (`mysql-service:3306`)
- `backend-deployment.yaml`: Spring Boot container deployment (`smart-canteen-backend:1.0`) with ConfigMap and Secrets for `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`
- `frontend-deployment.yaml`: Nginx / lightweight web server serving static HTML/CSS/JS
- `ingress.yaml`: Ingress routing for frontend and backend APIs

The backend application is already architected to connect directly to `mysql-service` without code modifications.

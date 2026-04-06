echo "========================"
echo "Build Docker images"
echo "========================"
docker build --no-cache -t java-html-backend:latest backend/
docker build --no-cache -t java-html-frontend:latest frontend/

echo "========================"
echo "Load images into kind"
echo "========================"
kind load docker-image java-html-backend:latest --name gili
kind load docker-image java-html-frontend:latest --name gili

echo "========================"
echo "Restart the deployments"
echo "========================"
kubectl rollout restart deployment/java-backend -n java-html-project
kubectl rollout restart deployment/html-frontend -n java-html-project

echo "==================================="
echo "Wait for deployments availability"
echo "==================================="
kubectl rollout status deployment/java-backend -n java-html-project
kubectl rollout status deployment/html-frontend -n java-html-project

echo "==============="
echo "Check on Hosts"
echo "==============="
curl -H "Host: java-html.local" http://127.0.0.1:8080/resourcelist.html
curl -H "Host: api.java-html.local" http://127.0.0.1:8080/


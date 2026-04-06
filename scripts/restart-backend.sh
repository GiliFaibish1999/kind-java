echo "========================"
echo "Build Docker image"
echo "========================"
docker build --no-cache -t java-html-backend:latest backend/

echo "========================"
echo "Load image into kind"
echo "========================"
kind load docker-image java-html-backend:latest --name gili

echo "========================"
echo "Restart the deployment"
echo "========================"
kubectl rollout restart deployment/java-backend -n java-html-project
# kubectl apply -f k8s/backend-deployment.yaml

echo "================================="
echo "Wait for deployment availability"
echo "================================="
kubectl rollout status deployment/java-backend -n java-html-project

echo "==============="
echo "Check on Host"
echo "==============="
curl -H "Host: api.java-html.local" http://127.0.0.1:8080/ 
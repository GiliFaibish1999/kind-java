echo "========================"
echo "Build Docker image"
echo "========================"
docker build --no-cache -t java-html-frontend:latest frontend/

echo "========================"
echo "Load image into kind"
echo "========================"
kind load docker-image java-html-frontend:latest --name gili

echo "========================"
echo "Restart the deployment"
echo "========================"
kubectl rollout restart deployment/html-frontend -n java-html-project

echo "================================="
echo "Wait for deployment availability"
echo "================================="
kubectl rollout status deployment/html-frontend -n java-html-project

echo "==============="
echo "Check on Host"
echo "==============="
curl -H "Host: java-html.local" http://127.0.0.1:8080/resourcelist.html

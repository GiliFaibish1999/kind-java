echo "========================"
echo "Install Monitoring Stack"
echo "========================"

kubectl apply -f monitoring/namespace.yaml
kubectl apply -f monitoring/prometheus.yaml
kubectl apply -f monitoring/prometheus-rbac.yaml
kubectl apply -f monitoring/grafana.yaml

echo "========================"
echo "Wait for monitoring"
echo "========================"

kubectl rollout status deployment/prometheus -n monitoring
kubectl rollout status deployment/grafana -n monitoring

echo "========================"
echo "Done"
echo "========================"
echo "Then test:"
echo "Prometheus: http://localhost:9090"
echo "Grafana:  http://localhost:3000"
echo "login:"
echo "user: admin"
echo "pass: admin"
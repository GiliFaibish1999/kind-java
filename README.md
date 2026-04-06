
# 🐳☸️☕ Kind Cluster Java Project ☕☸️🐳
A multi-node Kubernetes (Kind) cluster running a full frontend-backend static application, with observability using Prometheus & Grafana, and modern networking via Gateway API + Traefik.

---

## Documentation Parts

1) **[Overview](#-overview-)**
2) **[Architecture](#️-architecture-️)**
3) **[Cluster Setup](#️-cluster-setup-️)**
4) **[Backend (Java)](#-backend-java-)**
5) **[Frontend](#-frontend-)**
6) **[Observability](#️-observability-️)**
7) **[Whole System Work Example](#-whole-system-work-example-)**
8) **[Scripts to run the project](#️-scripts-to-run-the-project-️)**

---

## 💎 Overview 💎

This project demonstrates a real DevOps-style system running locally on Kubernetes:

* **🌐 Frontend (Nginx) -** serves a dynamic web UI
* **☕ Backend (Java HTTP server) -** exposes REST APIs and metrics
* **📊 Prometheus -** scrapes backend metrics
* **📈 Grafana -** visualizes system behavior
* **🚦 Traefik Gateway API -** routes traffic between services

---

## 🛠️ Architecture 🛠️
<img src="./docs/kind-arch.png" alt="ar" style="width:600px;height:380px;"/> <br />
<br />

---

## ⚙️ Cluster Setup ⚙️
* Kubernetes: Kind (multi-node cluster)
* Nodes:
    * control-plane
    * gili-worker
    * gili-worker2
    * gili-worker3
* Networking:
    * Gateway API (gateway.networking.k8s.io)
    * Traefik as Gateway controller

---

## ☕ Backend (Java) ☕
**Host:**
```
api.java-html.local
```
**Custom lightweight HTTP server with:**
| **Endpoint** | **Description** |
| ----------------------- | -------------------- |
| ```/api/health``` |	 Health check |
| ```/api/resources``` |	 List all resources |
| ```/api/resources/{id}``` |	 Get resource details |
| ```/metrics``` |	 Prometheus metrics |

---

## 🌐 Frontend 🌐
**Host:**
```
api.java-html.local
```
**Runs on:**
```
http://java-html.local:8080
```
<br /> <img src="./docs/frontend.gif" alt="front" style="width:400px;height:250px;"/> <br />

---

## 👁️ Observability 👁️
### 📊 Prometheus

* **Scrapes backend via:**
    ```
    /metrics
    ```

* **Uses:**
    * Kubernetes pod annotations
    * or static scrape config
### 📈 Grafana
* **Displays:**
    * request rates
    * error rates
    * endpoint usage

---

## 🎬 Whole System Work Example 🎬
<img src="./docs/sys-demo.gif" alt="demo" style="width:850px;height:400px;"/> <br />

---

## ❇️ Scripts to run the project ❇️

🧩 **[Fix /etc/hosts](./scripts/hosts.sh)**
<br />

🧩 **[Start all](./scripts/start.sh)**
<br />

🧩 **[Restart Backend](./scripts/restart-backend.sh)** 
<br />

🧩 **[Restart Frontend](./scripts/restart-frontend.sh)**
<br />

🧩 **[Restart Backend & Frontend](./scripts/restart-b-f.sh)**
<br />

🧩 **[Add monitoring](./scripts/add-monitoring.sh)**
<br />

🧩 **[test Grafana (health - can replace with anything else)](./scripts/test-grafana.sh)**
<br />

---

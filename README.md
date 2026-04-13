# Microservices Application + Monitoring Stack on Docker Swarm

## 📌 About the Project

This project demonstrates the deployment of a **microservices application** and a **monitoring stack** in a **Docker Swarm** environment running on top of three virtual machines created with **Vagrant**.

The project implements:
- Application metrics collection using **Micrometer**
- Centralized log collection via **Promtail + Loki**
- Infrastructure and application monitoring through **Prometheus**, **cAdvisor**, **Node Exporter**, **Blackbox Exporter**
- Visualization in **Grafana**
- Critical event notifications via **Alertmanager** (email + Telegram)

---

## 🧱 Architecture

| Component               | Technologies                                                              |
|------------------------|---------------------------------------------------------------------------|
| Orchestration          | Docker Swarm (3 nodes)                                                    |
| Virtualization         | Vagrant (VirtualBox)                                                      |
| Microservices          | Spring Boot, RabbitMQ, Micrometer                                         |
| Metrics Collection     | Prometheus, cAdvisor, Node Exporter, Blackbox Exporter                    |
| Logging                | Loki, Promtail                                                            |
| Visualization          | Grafana                                                                   |
| Alerting               | Alertmanager (email + Telegram)                                           |

---

## 🚀 Project Setup

### 1. Clone the Repository

`git clone https://github.com/ingvar-kov/docker_swarm_microservice_booking_app.git`
`cd docker_swarm_microservice_booking_app`

### 2. Start Virtual Machines

bash

`vagrant up`
`
After the VMs are up, Docker Swarm will be automatically initialized.

### 3. Deploy Stacks
bash

`# Deploy microservices application`
`docker stack deploy -c docker-compose-app.yml app`

`# Deploy monitoring stack`
`docker stack deploy -c docker-compose-monitoring.yml monitoring`

### 📊 Application Metrics (Micrometer)

The following counters have been added to the services:
Metric	Location
Messages sent to RabbitMQ	booking-service/QueueProducer.java
Messages processed from RabbitMQ	report-service/QueueConsumer.java
Number of bookings	booking-service/BookingServiceImplementation.java
Requests to gateway	gateway-service/JwtFilter.java
Authentication requests	session-service/SessionServiceImplementation.java

Metrics are available in Prometheus at:
http://<any-node-ip>:9090

### 🖥️ Monitoring Stack

Services deployed in the monitoring stack:
Service	Port	Purpose
Prometheus	9090	Metrics collection
Loki	3100	Log storage
Promtail	-	Container log collection
Node Exporter	9100	Host metrics
cAdvisor	8080	Container metrics
Blackbox Exporter	9115	External service availability (e.g., google.com)
Grafana	3000	Visualization
Alertmanager	9093	Alert handling
Verification

    Prometheus targets: http://localhost:9090/targets

    Grafana: http://localhost:3000 (default login/password: admin/admin)

### 📈 Grafana Dashboard

A Monitoring dashboard has been created displaying:

    Number of nodes, containers, and stacks

    CPU and RAM usage per service and per node

    Available/used disk space

    External resource availability (google.com)

    Business metrics:

        rabbitmq_messages_sent_total

        rabbitmq_messages_processed_total

        bookings_total

        gateway_requests_total

        auth_requests_total

    Application logs ({com_docker_stack_namespace="app"})

### 🚨 Alerting (Alertmanager)
Alert Rules (prometheus/alerts.yml)
Condition	Description
(node_memory_MemAvailable_bytes / 1024 / 1024) < 100	Available memory less than 100 MB
(node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes) / 1024 / 1024 > 1024	RAM usage > 1 GB
Service CPU > 10%	Microservice CPU overload
Notification Configuration

    Email — configured via SMTP in alertmanager.yml

    Telegram — configuration is present, but requires VPN to access Telegram API (not available in current environment)

Alert Verification

    Prometheus web interface → Alerts

    Email notifications are received when conditions are violated

    Alertmanager logs show Telegram send attempts

bash

`docker service logs monitoring_alertmanager`

### 🧪 Testing

    All services in app and monitoring stacks are running stably

    Prometheus detects all targets

    All metrics and logs are displayed in Grafana

    Alerts are received via email when thresholds are exceeded

### 🧰 Technologies Used

    Java + Spring Boot

    Micrometer

    RabbitMQ

    Docker / Docker Swarm

    Vagrant

    Prometheus + Grafana + Loki + Alertmanager

    Node Exporter, cAdvisor, Blackbox Exporter

### 📂 Project Structure
text

.
├── Vagrantfile
├── docker-compose-app.yml
├── docker-compose-monitoring.yml
├── prometheus/
│   ├── prometheus.yml
│   └── alerts.yml
├── loki/
│   └── loki-config.yml
├── promtail/
│   └── promtail-config.yml
├── alertmanager/
│   └── alertmanager.yml
├── services/
│   ├── booking-service/
│   ├── report-service/
│   ├── gateway-service/
│   └── session-service/
└── README.md


# Микросервисное приложение + Стек мониторинга в Docker Swarm

## 📌 О проекте

Проект демонстрирует развёртывание **микросервисного приложения** и **стека мониторинга** в среде **Docker Swarm**, работающего поверх трёх виртуальных машин, созданных с помощью **Vagrant**.

В рамках проекта реализовано:
- Сбор метрик приложения с помощью **Micrometer**
- Централизованный сбор логов через **Promtail + Loki**
- Мониторинг инфраструктуры и приложения через **Prometheus**, **cAdvisor**, **Node Exporter**, **Blackbox Exporter**
- Визуализация в **Grafana**
- Оповещения о критических событиях через **Alertmanager** (email + Telegram)

---

## 🧱 Архитектура

| Компонент               | Технологии                                                                 |
|------------------------|----------------------------------------------------------------------------|
| Оркестрация            | Docker Swarm (3 ноды)                                                      |
| Виртуализация          | Vagrant (VirtualBox)                                                       |
| Микросервисы           | Spring Boot, RabbitMQ, Micrometer                                          |
| Сбор метрик            | Prometheus, cAdvisor, Node Exporter, Blackbox Exporter                     |
| Логи                   | Loki, Promtail                                                             |
| Визуализация           | Grafana                                                                    |
| Алертинг               | Alertmanager (email + Telegram)                                            |

---

## 🚀 Запуск проекта

### 1. Клонирование репозитория

`git clone https://github.com/ingvar-kov/docker_swarm_microservice_booking_app.git`
`cd docker_swarm_microservice_booking_app`

### 2. Запуск виртуальных машин
bash

`vagrant up`

После поднятия ВМ будет автоматически инициализирован Docker Swarm.

### 3. Деплой стеков
bash

`# Деплой микросервисного приложения`
`docker stack deploy -c docker-compose-app.yml app`

`# Деплой стека мониторинга`
`docker stack deploy -c docker-compose-monitoring.yml monitoring`

### 📊 Метрики приложения (Micrometer)

В сервисы добавлены счётчики:
Метрика	Где считается
Отправленные сообщения в RabbitMQ	booking-service/QueueProducer.java
Обработанные сообщения в RabbitMQ	report-service/QueueConsumer.java
Количество бронирований	booking-service/BookingServiceImplementation.java
Запросы на gateway	gateway-service/JwtFilter.java
Запросы на авторизацию	session-service/SessionServiceImplementation.java

Метрики доступны в Prometheus по адресу:
http://<any-node-ip>:9090

### 🖥️ Стек мониторинга

Сервисы, развёрнутые в стеке monitoring:
Сервис	Порт	Назначение
Prometheus	9090	Сбор метрик
Loki	3100	Хранение логов
Promtail	-	Сбор логов контейнеров
Node Exporter	9100	Метрики хоста
cAdvisor	8080	Метрики контейнеров
Blackbox Exporter	9115	Проверка доступности (например, google.com)
Grafana	3000	Визуализация
Alertmanager	9093	Обработка алертов
Проверка работы

    Prometheus targets: http://localhost:9090/targets

    Grafana: http://localhost:3000 (логин/пароль по умолчанию: admin/admin)

### 📈 Дашборд Grafana

Создан дашборд Monitoring, на котором отображаются:

    Количество нод, контейнеров, стеков

    Использование CPU и RAM по сервисам и узлам

    Доступная/занятая память на диске

    Доступность внешних ресурсов (google.com)

    Бизнес-метрики:

        rabbitmq_messages_sent_total

        rabbitmq_messages_processed_total

        bookings_total

        gateway_requests_total

        auth_requests_total

    Логи приложения ({com_docker_stack_namespace="app"})

### 🚨 Алертинг (Alertmanager)
Правила алертов (prometheus/alerts.yml)
Условие	Описание
(node_memory_MemAvailable_bytes / 1024 / 1024) < 100	Свободной памяти менее 100 Мб
(node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes) / 1024 / 1024 > 1024	Использовано RAM > 1 Гб
CPU сервиса > 10%	Превышение нагрузки на микросервис
Настройка уведомлений

    Email — настроен через SMTP в alertmanager.yml

    Telegram — конфигурация присутствует, но требует VPN для доступа к API Telegram (в текущей среде отправка невозможна)

Проверка срабатывания

    Веб-интерфейс Prometheus → Alerts

    Приходят письма на email при нарушении условий

    В логах Alertmanager видны попытки отправки в Telegram

bash

`docker service logs monitoring_alertmanager`

### 🧪 Тестирование

    Все сервисы стека app и monitoring запущены и работают стабильно

    Prometheus видит все targets

    В Grafana отображаются все метрики и логи

    Алерты приходят на почту при превышении порогов

### 🧰 Используемые технологии

    Java + Spring Boot

    Micrometer

    RabbitMQ

    Docker / Docker Swarm

    Vagrant

    Prometheus + Grafana + Loki + Alertmanager

    Node Exporter, cAdvisor, Blackbox Exporter

### 📂 Структура проекта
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
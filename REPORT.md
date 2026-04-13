# Отчёт по выполнению задания DO9_Monitoring

## Part 1. Получение метрик и логов

### 1.1. Использовать Docker Swarm из первого проекта.

- ![Основные файлы и Vagrant](img/p1_1.png)
- Скопированы для дальнейшего использования Dockerfile для сервисов, Docker compose файл, а также скрипты для инициализации swarm и Vagrantfile.

### 1.2. Написать при помощи библиотеки Micrometer сборщики следующих метрик приложения:
- количество отправленных сообщений в rabbitmq;
- количество обработанных сообщений в rabbitmq;
- количество бронирований;
- количество полученных запросов на gateway;
- количество полученных запросов на авторизацию пользователей.

- ![Зависимости pom.xml](img/p1_2.png)
- Для сбора метрик и мониторинга приложения добавлены зависимости в pom.xml, которые подключают библиотеку Micrometer для сервисов:
    * booking-service
    * report-service
    * gateway-service
    * session-service

- ![Настройка application.properties](img/p1_3.png)
- Для активации сбора метрик отредактированы файлы application.properties используемых сервисов:
    * services/booking-service/src/main/resources/application.properties
    * services/report-service/src/main/resources/application.properties
    * services/gateway-service/src/main/resources/application.properties
    * services/session-service/src/main/resources/application.properties

- ![Количество отправленных сообщений в RabbitMQ](img/p1_4.png)
- Для подсчета количества отправленных сообщений в RabbitMQ изменен файл booking-service/.../Statistics/QueueProducer.java, который отвечает за создание и отправку сообщения в RabbitMQ после оформления бронирования.
- Использованы инструменты Micrometer:
    * MeterRegistry — это центральный объект Micrometer, который Spring Boot сам создаёт и внедряет
    * Counter.builder(...).register(meterRegistry) — создаёт и регистрирует счётчик один раз
    * increment() — безопасно увеличивает значение

- ![Количество обработанных сообщений в RabbitMQ](img/p1_5.png)
- Для подсчета количества обработанных сообщений в RabbitMQ изменен файл report-service/.../Statistics/QueueConsumer.java, который отвечает за обработку очереди сообщений RabbitMQ.

- ![Количество бронирований](img/p1_6.png)
- Количество бронирований измеряется в файле booking-service/.../Service/BookingServiceImplementation.java, который содержит основную логику бронирований.

- ![Количество запросов на gateway](img/p1_7.png)
- Количество запросов на gateway подсчитывается в файле gateway-service/.../Security/JwtFilter.java, который отвечает за запросы gateway.

- ![Количество полученных запросов на авторизацию пользователей](img/p1_8.png)
- Количество полученных запросов на авторизацию пользователей считается в session-service/.../SessionServiceImplementation.java, который отвечает за запросы на авторизацию пользователей.

- ![Пересборка образов](img/p1_9.png)
- Были пересобраны и отправлены в репозиторий Docker Hub образы измененных микросервисов:
    * booking-service
    * report-service
    * gateway-service
    * session-service

### 1.3. Добавить логи приложения с помощью Loki.

- ![Promtail сервис](img/p1_10.png)
- Для сбора логов для Loki был добавлен сервис Promtail в стек мониторинга.

- ![Настройка Promtail](img/p1_13.png)
- Добавлена конфигурация Promtail

### 1.4. Создать новый стек для Docker Swarm из сервисов с Prometheus Server, Loki, node_exporter, blackbox_exporter, cAdvisor. Проверить получение метрик на порту 9090 через браузер.

- ![Настройки Prometheus](img/p1_11.png)
- Создан файл `prometheus.yml` с конфигурацией Prometheus. Аналогично были добавлены конфигурационные файлы yml для loki и blackbox.

- ![Мониторинг стек](img/p1_12.png)
- Создан файл `docker-compose-monitoring.yml.` для стека Docker Swarm из сервисов Prometheus Server, Loki, node_exporter, blackbox_exporter, cAdvisor.

- ![Запуск стеков](img/p1_14.png)
- Стеки app и monitoring были успешно запущены.

- ![App stack](img/p1_15.png)
- Сервисы стека приложения корректно запущены и работают.

- ![Monitoring stack](img/p1_16.png)
- Сервисы стека мониторинга корректно запущены и работают.

- ![Работа Prometheus](img/p1_17.png)
- По адресу `http://localhost:9090/targets` корректно отображаются все сервисы.

- ![Работа Prometheus](img/p1_18.png)
- Были обработаны следующие запросы:
    * rabbitmq_messages_sent_total - Отправленные сообщения в RabbitMQ
    * rabbitmq_messages_processed_total - Обработанные сообщения в RabbitMQ
    * bookings_total - Количество бронирований
    * gateway_requests_total - Запросы на gateway
    * auth_requests_total - Запросы на авторизацию

## Part 2. Визуализация

### 2.1. Развернуть grafana как новый сервис в стеке мониторинга.

- ![Grafana в стеке мониторинга](img/p2_1.png)
- В файл docker-compose для стека мониторинга добавлен контейнер grafana на порте 3000.

- ![Grafana источники](img/p2_2.png)
- В сервисе Grafana корректно отображаются источники Prometheus и Loki.

- ![Запросы PromQL](img/p2_3.png)
- Для каждой метрики на дашборд был добавлен запрос PromQL:
    * количество нод `count(count by (instance) (node_cpu_seconds_total{job="node_exporter"}))`
    * количество контейнеров `count(count by (id) (container_cpu_usage_seconds_total{id!="", id!="/"}))`
    * количество стеков `count(count by (container_label_com_docker_stack_namespace) (container_last_seen{container_label_com_docker_stack_namespace!=""}))`
    * использование CPU по сервисам `sum(rate(container_cpu_usage_seconds_total{container_label_com_docker_swarm_service_name=~"app_.*"}[5m])) by (container_label_com_docker_swarm_service_name)`
    * использование CPU по ядрам и узлам `100 - (avg(rate(node_cpu_seconds_total{instance="192.168.57.1*", mode="idle"}[5m])) * 100)`
    * затраченная RAM `node_memory_MemTotal_bytes{instance="192.168.57.1*"} - node_memory_MemAvailable_bytes{instance="192.168.57.1*"}`
    * доступная и занятая память `node_filesystem_free_bytes{instance="192.168.57.1*", mountpoint="/", fstype!="tmpfs"}`
    * количество CPU `sum(count by (cpu, instance) (node_cpu_seconds_total{job="node_exporter", mode="user"}))`
    * доступность google.com `probe_success{instance="https://google.com"}`
    * количество отправленных сообщений в rabbitmq `rabbitmq_messages_sent_total`
    * количество обработанных сообщений в rabbitmq `rabbitmq_messages_processed_total`
    * количество бронирований `bookings_total`
    * количество полученных запросов на gateway `gateway_requests_total`
    * количество полученных запросов на авторизацию пользователей `auth_requests_total`
    * логи приложения `{com_docker_stack_namespace="app"}` для источника Loki

- ![Dashboard Monitoring](img/p2_4.png)
- Готовый дашборд `Monitoring`, который отображает все требуемые метрики.

## Part 3. Отслеживание критических событий

### 3.1. Развернуть Alert Manager как новый сервис в стеке монтиторинга.

- ![Alert manager service](img/p3_1.png)
- В файл docker-compose для стека мониторинга добавлен сервис Alert Manager.

- ![Alert manager конфигурация](img/p3_8.png)
- В сервисе Prometheus корректно отображается новый сервис alertmanager.

### 3.2. Добавить следующие события.

- ![Prometheus alerts](img/p3_3.png)
- Создан файл `prometheus/alerts.yml` с правилами критических событий.
    * доступная память меньше 100 Мб `(node_memory_MemAvailable_bytes / 1024 / 1024) < 100`
    * затраченная RAM больше 1 Гб `(node_memory_MemTotal_bytes - node_memory_MemAvailable_bytes) / 1024 / 1024 > 1024`
    * использование CPU по сервису превышает 10% `sum by (container_label_com_docker_swarm_service_name) (rate(container_cpu_usage_seconds_total{container_label_com_docker_stack_namespace="app"}[5m])) * 100 > 10`

- ![Prometheus настройки](img/p3_4.png)
- В настройки prometheus.yml внесены изменения, добавлен alert manager.

- ![Prometheus alerts](img/p3_6.png)
- В веб интерфейсе Prometheus отображаются правила алертов.

### 3.3. Настроить получение оповещений через личные email и Телеграм.

- ![Настройки для alertmanager](img/p3_9.png)
- Настроен alertmanager.yml на получение оповещений через личные email и Телеграм.

- ![Alert при загрузке процессора](img/p3_7.png)
- При превышении 10% использования CPU по сервису видно срабатывание алерта.

- ![Alert уведомление на почту](img/p3_5.png)
- На личную почту пришло оповещение.

- ![Alert при загрузке памяти](img/p3_11.png)
- При превышении использования RAM более 1 Гб на ноде видно срабатывание алерта.

- ![Alert уведомление на почту](img/p3_10.png)
- На личную почту пришло оповещение.

- ![Alert телеграм](img/p3_12.png)
- На текущий момент отправка сообщений в telegram без использования VPN невозможна. В логах `docker service logs monitoring_alertmanager` видно, что сервис пытется отправить сообщение, но не может подключиться к telegram API.

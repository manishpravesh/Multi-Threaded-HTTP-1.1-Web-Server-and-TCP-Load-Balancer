# Multi-Threaded HTTP/1.1 Web Server and TCP Load Balancer

Raw HTTP/1.1 web server and TCP load balancer in Java.

## Project Structure

```text
.
|-- pom.xml
|-- server
|   |-- pom.xml
|   `-- src/main/java/com/akani/server/ServerMain.java
|-- loadbalancer
|   |-- pom.xml
|   `-- src/main/java/com/akani/loadbalancer/LoadBalancerMain.java
|-- README.md
`-- DECISIONS.md
```

## Modules

- `server`: will contain the raw HTTP/1.1 web server.
- `loadbalancer`: will contain the TCP load balancer.

## Build

```powershell
mvn clean package
```

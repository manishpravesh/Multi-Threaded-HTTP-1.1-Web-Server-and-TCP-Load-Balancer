# Technical Decisions

## Maven multi-module project

The project uses one root Maven build with two child modules: `server` and `loadbalancer`. This keeps the code in one repository while still separating the HTTP server from the load balancer. Each module can later build into its own runnable program.

## Separate server and load balancer modules

The HTTP server and load balancer are separate modules because they represent separate processes in the final architecture. A real load balancer runs in front of backend servers, accepts client traffic, and forwards it to server instances. Keeping them separate from the start makes that architecture visible in the code.

## Java 21

The project targets Java 21 because it is a long-term support version and is already installed locally. It gives us a modern Java runtime while staying stable for a resume project.

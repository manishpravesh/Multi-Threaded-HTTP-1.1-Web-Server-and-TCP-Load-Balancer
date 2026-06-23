# Technical Decisions

## Maven multi-module project

The project uses one root Maven build with two child modules: `server` and `loadbalancer`. This keeps the code in one repository while still separating the HTTP server from the load balancer. Each module can later build into its own runnable program.

## Separate server and load balancer modules

The HTTP server and load balancer are separate modules because they represent separate processes in the final architecture. A real load balancer runs in front of backend servers, accepts client traffic, and forwards it to server instances. Keeping them separate from the start makes that architecture visible in the code.

## Java 21

The project targets Java 21 because it is a long-term support version and is already installed locally. It gives us a modern Java runtime while staying stable for a resume project.

## Manual HTTP parsing

The server reads raw bytes from `InputStream` and parses the HTTP request itself. This keeps the project focused on what frameworks normally hide: TCP connections, request lines, headers, bodies, and response formatting.

## Content-Length bodies only

The first version supports request bodies using `Content-Length`. It intentionally skips chunked transfer encoding because chunked parsing adds protocol complexity that is better saved for a later version.

## Connection close

Every server response includes `Connection: close`. This avoids HTTP keep-alive state management in v1 and keeps each socket lifecycle simple: one request, one response, close.

## Fixed thread pool

The HTTP server uses a fixed worker pool. This prevents creating an unbounded number of threads under load and makes saturation behavior easier to reason about.

## Round-robin load balancing

The load balancer uses round-robin because all three backend servers are treated as equal. It is simple, stateless per request, and enough for the v1 architecture.

## AtomicInteger for backend selection

Multiple proxy workers can ask for the next backend at the same time. `AtomicInteger` makes the round-robin counter safe without using a larger synchronized block.

## CopyOnWriteArrayList for active backends

The active backend list is read often and changed rarely. `CopyOnWriteArrayList` keeps reads simple while health checks add or remove backends.

## Health checks

The load balancer checks `/health` on every backend at a fixed interval. Healthy backends are added to rotation, and failed backends are removed until they respond again.

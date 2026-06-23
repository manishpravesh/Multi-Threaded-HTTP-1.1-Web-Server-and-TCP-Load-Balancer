package com.akani.loadbalancer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class BackendRegistry {
    private final List<Backend> allBackends;
    private final CopyOnWriteArrayList<Backend> activeBackends;
    private final AtomicInteger counter;

    public BackendRegistry(List<Backend> backends) {
        this.allBackends = List.copyOf(backends);
        this.activeBackends = new CopyOnWriteArrayList<>(backends);
        this.counter = new AtomicInteger(0);
    }

    public List<Backend> allBackends() {
        return allBackends;
    }

    public Backend getNextBackend() {
        if (activeBackends.isEmpty()) {
            throw new NoBackendAvailableException();
        }
        int index = Math.floorMod(counter.getAndIncrement(), activeBackends.size());
        return activeBackends.get(index);
    }

    public void markUp(Backend backend) {
        if (!activeBackends.contains(backend)) {
            activeBackends.add(backend);
            System.out.println("Backend marked UP: " + backend);
        }
    }

    public void markDown(Backend backend) {
        if (activeBackends.remove(backend)) {
            System.out.println("Backend marked DOWN: " + backend);
        }
    }
}

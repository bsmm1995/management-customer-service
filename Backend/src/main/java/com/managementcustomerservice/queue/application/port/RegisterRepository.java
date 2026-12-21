package com.managementcustomerservice.queue.application.port;

public interface RegisterRepository {
    long insert(String name);

    void rename(long id, String name);

    void retire(long id);
}

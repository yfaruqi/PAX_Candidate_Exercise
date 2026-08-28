package com.ping.envpromotion.model;

import java.util.Objects;

public class Connection {

    private String id;
    private String name;
    private String connectorId;

    public Connection() {}

    public Connection(String id, String name, String connectorId) {
        this.id = id;
        this.name = name;
        this.connectorId = connectorId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Connection)) return false;
        Connection that = (Connection) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(connectorId, that.connectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, connectorId);
    }

    @Override
    public String toString() {
        return "Connection{id='" + id + "', name='" + name + "', connectorId='" + connectorId + "'}";
    }
}

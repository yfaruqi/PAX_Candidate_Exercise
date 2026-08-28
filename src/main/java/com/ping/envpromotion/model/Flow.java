package com.ping.envpromotion.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Flow {

    private String id;
    private String name;
    private List<String> connectionIds = new ArrayList<>();

    public Flow() {}

    public Flow(String id, String name, List<String> connectionIds) {
        this.id = id;
        this.name = name;
        this.connectionIds = new ArrayList<>(connectionIds);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getConnectionIds() { return connectionIds; }
    public void setConnectionIds(List<String> connectionIds) { this.connectionIds = connectionIds; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flow)) return false;
        Flow that = (Flow) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(connectionIds, that.connectionIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, connectionIds);
    }

    @Override
    public String toString() {
        return "Flow{id='" + id + "', name='" + name + "', connectionIds=" + connectionIds + "}";
    }
}

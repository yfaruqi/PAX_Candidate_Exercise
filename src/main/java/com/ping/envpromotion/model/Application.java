package com.ping.envpromotion.model;

import java.util.Objects;

public class Application {

    private String id;
    private String name;
    private String type;
    private String protocol;

    public Application() {}

    public Application(String id, String name, String type, String protocol) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.protocol = protocol;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Application)) return false;
        Application that = (Application) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(type, that.type)
                && Objects.equals(protocol, that.protocol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, type, protocol);
    }

    @Override
    public String toString() {
        return "Application{id='" + id + "', name='" + name + "', type='" + type + "', protocol='" + protocol + "'}";
    }
}

package com.ping.envpromotion.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AuthenticationPolicy {

    private String id;
    private String name;
    private List<String> applicationIds = new ArrayList<>();

    public AuthenticationPolicy() {}

    public AuthenticationPolicy(String id, String name, List<String> applicationIds) {
        this.id = id;
        this.name = name;
        this.applicationIds = new ArrayList<>(applicationIds);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getApplicationIds() { return applicationIds; }
    public void setApplicationIds(List<String> applicationIds) { this.applicationIds = applicationIds; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthenticationPolicy)) return false;
        AuthenticationPolicy that = (AuthenticationPolicy) o;
        return Objects.equals(id, that.id)
                && Objects.equals(name, that.name)
                && Objects.equals(applicationIds, that.applicationIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, applicationIds);
    }

    @Override
    public String toString() {
        return "AuthenticationPolicy{id='" + id + "', name='" + name + "', applicationIds=" + applicationIds + "}";
    }
}

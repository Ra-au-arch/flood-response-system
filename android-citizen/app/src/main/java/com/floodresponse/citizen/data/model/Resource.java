package com.floodresponse.citizen.data.model;

import java.io.Serializable;

public class Resource implements Serializable {
    private String resourceName;
    private int quantity;
    private String iconName;

    public Resource() {
    }

    public Resource(String resourceName, int quantity, String iconName) {
        this.resourceName = resourceName;
        this.quantity = quantity;
        this.iconName = iconName;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }
}

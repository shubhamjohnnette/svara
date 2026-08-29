package com.resuming.svara.dto;

import java.util.List;

public class SyncContactsRequest {
    private List<String> phones;

    public SyncContactsRequest() {
    }

    public SyncContactsRequest(List<String> phones) {
        this.phones = phones;
    }

    public List<String> getPhones() {
        return phones;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }
}

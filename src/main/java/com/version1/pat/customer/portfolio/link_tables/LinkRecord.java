package com.version1.pat.customer.portfolio.link_tables;

public interface LinkRecord {

    abstract Long getLinkedFromId();
    abstract String getLinkedFromName();
    abstract Long getLinkedToId();
    abstract String getLinkedToName();

    default String getId() {
        return getLinkedFromId() + "_" + this.getLinkedToId();
    }
}

package com.version1.pat.customer.changelog;

import com.version1.pat.boot.SpringBeans;
import lombok.extern.slf4j.Slf4j;

import javax.persistence.PreRemove;

@Slf4j
public class EntityChangelogListener {

    @PreRemove
    public void preRemove(Object o) {
        com.version1.pat.customer.portfolio.Entity e = (com.version1.pat.customer.portfolio.Entity)o;
        ChangeLogService changeLogService = SpringBeans.getBean(ChangeLogService.class);
        changeLogService.recordDelete(e);
    }
}

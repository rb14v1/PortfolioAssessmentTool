package com.version1.pat.carboncalculator.integration.model.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class HostMachine {
    public String processor;
    public int sockets;
    public int cores;
    public int threads;
    public double memory;
}

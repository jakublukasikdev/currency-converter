package com.currencyapp.model;

public class Currency {
    private final String code;
    private final String name;
    private final String flag;

    public Currency(String code, String name, String flag) {
        this.code = code;
        this.name = name;
        this.flag = flag;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getFlag() { return flag; }

    @Override
    public String toString() {
        return flag + "  " + code + " – " + name;
    }
}

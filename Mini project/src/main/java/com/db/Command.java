package com.db;

import com.db.enums.CommandType;

public class Command {
    private final CommandType type;
    private final Integer key;
    private final String rawValue;
    private final Long ttl;

    public Command(CommandType type, Integer key, String rawValue, Long ttl) {
        this.type = type;
        this.key = key;
        this.rawValue = rawValue;
        this.ttl = ttl;
    }

    public CommandType getType() {
        return type;
    }

    public Integer getKey() {
        return key;
    }

    public String getRawValue() {
        return rawValue;
    }

    public Long getTtl() {
        return ttl;
    }
}

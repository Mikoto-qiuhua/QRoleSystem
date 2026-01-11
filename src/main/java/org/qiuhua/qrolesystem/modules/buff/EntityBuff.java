package org.qiuhua.qrolesystem.modules.buff;

import lombok.Getter;


import java.util.concurrent.ConcurrentHashMap;

public class EntityBuff {

    @Getter
    private final ConcurrentHashMap<String, BuffData> globalBuffList = new ConcurrentHashMap<>();



}

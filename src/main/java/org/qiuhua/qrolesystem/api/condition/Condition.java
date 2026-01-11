package org.qiuhua.qrolesystem.api.condition;

import org.qiuhua.qrolesystem.modules.condition.ConditionManager;

import javax.annotation.Nullable;

public class Condition {

    /**
     * 注册一个条件类型
     * @param id
     * @param condition
     */
    public static void register(String id, ICondition condition){
        ConditionManager.register(id, condition);
    }


    /**
     * 获取一个条件类型
     * @param id
     * @return
     */
    @Nullable
    public static ICondition get(String id){
        return ConditionManager.conditionManager.get(id);
    }













}

package org.qiuhua.qrolesystem.modules.buff;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.qiuhua.qrolesystem.Main;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ToString
public class BuffData {

    /**
     * buff的内部id  这个id重复则覆盖 会按新的时间和剩余时间进行刷新
     */
    @Getter
    private final String buffId;

    /**
     * buff的展示名称  可以重复 仅为展示名称
     */
    @Getter
    private final String buffName;

    @Getter
    private final List<String> buffAttribute;


    /**
     * 记录全部参数的值
     */
    @Getter
    private final Map<String, Object> data = new HashMap<>();


    /**
     * buff剩余时间
     */
    @Getter
    @Setter
    private Integer buffTime;

    public BuffData(String buffId, String buffName, List<String> buffAttribute, Integer buffTime, Map<String, Object> data){
        this.buffId = buffId;
        this.buffAttribute = buffAttribute;
        this.buffName = buffName;
        this.buffTime = buffTime;
        data.put("buffId", buffId);
        data.put("buffName", buffName);
        data.put("info", buffAttribute);
        data.put("time", buffTime);
        this.data.putAll(data);
    }

    /**
     * 检查时间该buff是否结束
     * @return 返回是否结束 false=持续 true=结束
     */
    public Boolean timeCheck(){
        if(buffTime == -1) return false;
        buffTime = buffTime - 5;
        Main.log("buff " + buffId + " " + buffTime + " | " + data);
        return buffTime <= 0;
    }


}

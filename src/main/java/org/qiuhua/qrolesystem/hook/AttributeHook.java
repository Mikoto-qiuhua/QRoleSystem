package org.qiuhua.qrolesystem.hook;

import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.hook.attributesystem.AttributeAP;
import org.qiuhua.qrolesystem.hook.attributesystem.AttributeAS;
import org.qiuhua.qrolesystem.hook.attributesystem.AttributeAXH;
import org.qiuhua.qrolesystem.hook.attributesystem.IAttributeSystem;

public class AttributeHook {

    public static IAttributeSystem attribute;


    /**
     * 注册指定的属性系统
     */
    public static void register(){
        if(PluginConfig.attribute.getType().equalsIgnoreCase("AttributeSystem")){
            attribute = new AttributeAS();
            Main.plugin.getLogger().info("已启用AttributeSystem属性获取兼容");
            return;
        }
        if(PluginConfig.attribute.getType().equalsIgnoreCase("AttributePlus")){
            attribute = new AttributeAP();
            Main.plugin.getLogger().info("已启用AttributePlus属性获取兼容");
            return;
        }
        if(PluginConfig.attribute.getType().equalsIgnoreCase("AstraXHero")){
            attribute = new AttributeAXH();
            Main.plugin.getLogger().info("已启用AstraXHero属性获取兼容");
            return;
        }
        Main.plugin.getLogger().info("未找到适配的属性插件");
    }


}

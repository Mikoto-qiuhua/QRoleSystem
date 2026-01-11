package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.qiuhua.qrolesystem.modules.role.RoleData;

public class RoleSwitchAfterEvents extends Event{
    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
    private static final HandlerList handlers = new HandlerList();


    @Getter
    private final Player player;

    @Getter
    private final RoleData after;

    @Getter
    private final RoleData before;

    public RoleSwitchAfterEvents(Player player, RoleData after, RoleData before){
        this.after = after;
        this.before = before;
        this.player = player;
    }


}

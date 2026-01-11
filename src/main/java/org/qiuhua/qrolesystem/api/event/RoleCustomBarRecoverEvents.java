package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import org.qiuhua.qrolesystem.modules.custombar.CustomBarData;
import org.qiuhua.qrolesystem.modules.role.RoleData;

public class RoleCustomBarRecoverEvents extends Event implements Cancellable {
    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled = false;

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean b) {
        cancelled = b;
    }

    @Getter
    private final Player player;

    @Getter
    private final RoleData roleData;

    @Getter
    private final CustomBarData customBarData;

    @Getter
    private final Double valueMax;

    @Getter
    private final Double value;
    public RoleCustomBarRecoverEvents(Player player, RoleData roleData, CustomBarData customBarData, Double value, Double valueMax){
        this.customBarData = customBarData;
        this.roleData = roleData;
        this.player = player;
        this.valueMax = valueMax;
        this.value = value;
    }


}

package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;


public class BowForceEvent extends Event implements Cancellable {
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
    private final double force;

    /**
     * 恢复角色生命值事件
     * @param player 玩家
     * @param force 蓄力拉弓的值
     */
    public BowForceEvent(@NotNull final Player player, final double force) {
        this.player = player;
        this.force = force;
    }

}

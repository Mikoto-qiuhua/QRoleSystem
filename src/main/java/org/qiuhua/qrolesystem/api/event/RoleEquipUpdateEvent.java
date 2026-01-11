package org.qiuhua.qrolesystem.api.event;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.role.SlotData;

public class RoleEquipUpdateEvent extends Event implements Cancellable {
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
    private final SlotData slot;

    @Getter
    private final ItemStack itemStack;

    @Getter
    private final Boolean isPut;

    public RoleEquipUpdateEvent(Player player, RoleData roleData, SlotData slot, ItemStack itemStack, Boolean isPut){
        this.itemStack = itemStack;
        this.slot = slot;
        this.roleData = roleData;
        this.player = player;
        this.isPut = isPut;

    }
}

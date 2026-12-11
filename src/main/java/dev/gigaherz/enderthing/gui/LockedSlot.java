package dev.gigaherz.enderthing.gui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class LockedSlot extends Slot
{
    public LockedSlot(Container inventoryIn, int index, int xPosition, int yPosition, Section section)
    {
        super(inventoryIn, index, xPosition, yPosition, section);
    }

    @Override
    public boolean mayPickup(Player playerIn)
    {
        return false;
    }

    @Override
    public boolean mayPlace(@Nullable ItemStack stack)
    {
        return false;
    }
}

package net.ribs.vintagedelight.block.entity;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Map;

/** Exercises the automation API without loading a world or touching player data. */
public final class FermentingJarInsertionRegression {
    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        // Vanilla bootstrap consults NeoForge's list when initializing feature flags.
        LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of());
        Bootstrap.bootStrap();
        checkOutputComponents();
        for (int slot = 0; slot < 6; slot++) {
            ItemStackHandler inventory = new ItemStackHandler(9);
            IItemHandler top = new FermentingJarItemHandler(inventory).forSide(Direction.UP);
            ItemStack offered = new ItemStack(Items.COBBLESTONE, 64);
            int simulated = top.insertItem(slot, offered, true).getCount();
            require(total(inventory) == 0, "simulation changed inventory");
            int actual = top.insertItem(slot, offered, false).getCount();
            require(simulated == actual, "simulation disagrees with execution");
            require(offered.getCount() == 64, "input stack was modified");
            for (int i = 0; i < 9; i++) {
                require(inventory.getStackInSlot(i).getCount() == (i == slot ? 64 : 0),
                        "insertion changed another slot");
            }
            require(top.insertItem(slot, new ItemStack(Items.COBBLESTONE, 1), false).getCount() == 1,
                    "full slot redirected to another slot");
        }

        ItemStackHandler inventory = new ItemStackHandler(9);
        IItemHandler top = new FermentingJarItemHandler(inventory).forSide(Direction.UP);
        inventory.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 60));
        int before = total(inventory);
        ItemStack offered = new ItemStack(Items.COBBLESTONE, 64);
        int simulated = ItemHandlerHelper.insertItemStacked(top, offered, true).getCount();
        require(total(inventory) == before, "stacked simulation changed inventory");
        int actual = ItemHandlerHelper.insertItemStacked(top, offered, false).getCount();
        require(simulated == actual && total(inventory) + actual == before + 64,
                "stacked insertion failed conservation or simulation parity");
        require(inventory.getStackInSlot(0).getCount() == 64
                && inventory.getStackInSlot(1).getCount() == 60, "stacked insertion distribution");
        for (int i = 0; i < 6; i++) {
            inventory.setStackInSlot(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        require(ItemHandlerHelper.insertItemStacked(top, offered, true).getCount() == 64
                && ItemHandlerHelper.insertItemStacked(top, offered, false).getCount() == 64,
                "full input inventory accepted items");

        for (Direction side : Direction.values()) {
            if (side == Direction.UP) continue;
            ItemStackHandler other = new ItemStackHandler(9);
            IItemHandler view = new FermentingJarItemHandler(other).forSide(side);
            int mapped = side == Direction.DOWN ? 7 : 6;
            view.insertItem(0, new ItemStack(Items.COBBLESTONE, 1), false);
            require(total(other) == 1 && other.getStackInSlot(mapped).getCount() == 1,
                    "side mapping changed");
        }
        System.out.println("FERMENTING_JAR_INSERTION_REGRESSION_OK");
    }

    private static int total(IItemHandler inventory) {
        int result = 0;
        for (int i = 0; i < inventory.getSlots(); i++) result += inventory.getStackInSlot(i).getCount();
        return result;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void checkOutputComponents() {
        ItemStackHandler inventory = new ItemStackHandler(9);
        for (int slot : new int[]{7, 8}) {
            ItemStack output = new ItemStack(Items.APPLE, 2);
            output.set(DataComponents.CUSTOM_NAME, Component.literal("Preserved"));
            output.set(DataComponents.MAX_STACK_SIZE, 4);
            require(FermentingJarBlockEntity.canOutput(inventory, slot, output), "empty output slot");
            require(!FermentingJarBlockEntity.canOutput(inventory, slot, output.copyWithCount(5)), "oversized output");
            inventory.setStackInSlot(slot, output.copy());
            require(FermentingJarBlockEntity.canOutput(inventory, slot, output), "exact fit");
            require(!FermentingJarBlockEntity.canOutput(inventory, slot, output.copyWithCount(3)), "overflow");
            output.set(DataComponents.CUSTOM_NAME, Component.literal("Other"));
            require(!FermentingJarBlockEntity.canOutput(inventory, slot, output), "different components");
            require(FermentingJarBlockEntity.canOutput(inventory, slot, ItemStack.EMPTY), "absent output");
        }
    }
}

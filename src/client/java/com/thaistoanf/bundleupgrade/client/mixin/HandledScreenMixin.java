package com.thaistoanf.bundleupgrade.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
    @Shadow @Final
    protected AbstractContainerMenu menu;

    @Shadow @Final
    protected Set<SlotWidget> quickCraftSlots;

    @Shadow
    private int quickCraftingButton;

    @Shadow
    private boolean isQuickCrafting() {
        throw new AssertionError();
    }

    @Shadow
    private void setQuickCrafting(boolean quickCrafting) {
        throw new AssertionError();
    }

    @Shadow
    protected abstract @Nullable SlotWidget getHoveredSlot();

    @Shadow
    protected abstract void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int mouseButton, ContainerInput containerInput);

    @Shadow
    private static int getContainerClickButton(MouseButtonEvent event) {
        throw new AssertionError();
    }

    // AbstractContainerScreen maps right-click to container click button index 1 (0 = primary, 1 = secondary).
    @Unique
    private static final int BUNDLEUPGRADE$CONTAINER_RIGHT_CLICK_BUTTON = 1;

    @Unique
    private final Set<Slot> bundleupgrade$bundleDragSlots = new HashSet<>();

    @Unique
    private boolean bundleupgrade$wasQuickCrafting;

    @Unique
    private boolean bundleupgrade$bundleDragArmed;

    @Unique
    private @Nullable SlotWidget bundleupgrade$bundleDragStartSlot;

    @Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At("HEAD"))
    private void bundleupgrade$beforeMouseClicked(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        this.bundleupgrade$wasQuickCrafting = this.isQuickCrafting();
    }

    @Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At("RETURN"))
    private void bundleupgrade$afterMouseClicked(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        boolean startedRightDrag = !this.bundleupgrade$wasQuickCrafting
                && this.isQuickCrafting()
                && event.isRightMouse()
                && this.quickCraftingButton == BUNDLEUPGRADE$CONTAINER_RIGHT_CLICK_BUTTON;
        if (startedRightDrag && bundleupgrade$hasContents(this.menu.getCarried())) {
            this.bundleupgrade$bundleDragArmed = true;
            this.bundleupgrade$bundleDragStartSlot = this.getHoveredSlot();
            this.bundleupgrade$bundleDragSlots.clear();
        } else if (!this.isQuickCrafting()) {
            this.bundleupgrade$resetBundleDrag();
        }
    }

    @Inject(method = "mouseDragged(Lnet/minecraft/client/input/MouseButtonEvent;DD)Z", at = @At("HEAD"), cancellable = true)
    private void bundleupgrade$onMouseDragged(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (!this.bundleupgrade$bundleDragArmed) {
            return;
        }
        if (!this.isQuickCrafting()
                || !event.isRightMouse()
                || !bundleupgrade$isBundle(this.menu.getCarried())) {
            this.bundleupgrade$resetBundleDrag();
            return;
        }

        SlotWidget startSlot = this.bundleupgrade$bundleDragStartSlot;
        this.bundleupgrade$bundleDragStartSlot = null;
        if (startSlot != null) {
            this.bundleupgrade$placeOneStack(startSlot);
        }
        this.bundleupgrade$placeOneStack(this.getHoveredSlot());

        this.quickCraftSlots.clear();
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void bundleupgrade$onMouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!this.bundleupgrade$bundleDragArmed) {
            return;
        }
        boolean placedAny = !this.bundleupgrade$bundleDragSlots.isEmpty();
        boolean sameButton = getContainerClickButton(event) == this.quickCraftingButton;
        this.bundleupgrade$resetBundleDrag();

        if (placedAny && sameButton) {
            this.setQuickCrafting(false);
            this.quickCraftSlots.clear();
            cir.setReturnValue(true);
        }
    }

    @Unique
    private void bundleupgrade$placeOneStack(@Nullable SlotWidget slotWidget) {
        if (slotWidget == null) {
            return;
        }
        Slot slot = slotWidget.slot();
        if (!slot.isActive() || slot.hasItem() || this.bundleupgrade$bundleDragSlots.contains(slot)) {
            return;
        }
        ItemStack bundle = this.menu.getCarried();
        BundleContents contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) {
            return;
        }
        int selected = contents.getSelectedItemIndex();
        ItemStackTemplate nextTemplate = selected >= 0 && selected < contents.size()
                ? contents.items().get(selected)
                : contents.items().getFirst();
        ItemStack next = nextTemplate.create();
        if (next.isEmpty() || !slot.mayPlace(next) || !this.menu.canDragTo(slot)) {
            return;
        }

        this.bundleupgrade$bundleDragSlots.add(slot);
        this.slotClicked(slotWidget, slot.index, BUNDLEUPGRADE$CONTAINER_RIGHT_CLICK_BUTTON, ContainerInput.PICKUP);
    }

    @Unique
    private void bundleupgrade$resetBundleDrag() {
        this.bundleupgrade$bundleDragArmed = false;
        this.bundleupgrade$bundleDragStartSlot = null;
        this.bundleupgrade$bundleDragSlots.clear();
    }

    @Unique
    private static boolean bundleupgrade$isBundle(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.getItem() instanceof BundleItem || stack.is(ItemTags.BUNDLES))
                && stack.has(DataComponents.BUNDLE_CONTENTS);
    }

    @Unique
    private static boolean bundleupgrade$hasContents(ItemStack stack) {
        if (!bundleupgrade$isBundle(stack)) {
            return false;
        }
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        return contents != null && !contents.isEmpty();
    }
}

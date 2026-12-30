package com.turtlearmymc.slotswap.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.turtlearmymc.slotswap.SwapManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	private static final int HEIGHT = 22;
	private static final int WIDTH = 24;
//	@Shadow
//	@Final
//	static private Identifier WIDGETS_TEXTURE;

	@Shadow
	@Final
	private MinecraftClient client;

	@Shadow @Final private static Identifier HOTBAR_SELECTION_TEXTURE;

	@Invoker("renderHotbarItem")
	public abstract void invokeRenderHotbarItem(
			DrawContext context, int x, int y, RenderTickCounter tickCounter, PlayerEntity player, ItemStack stack, int seed
	);

	@Inject(method = "renderMainHud",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/InGameHud;renderHeldItemTooltip(Lnet/minecraft/client/gui/DrawContext;)V",
					shift = At.Shift.BEFORE))
	public void renderHotbarSwap(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		if (MinecraftClient.getInstance().currentScreen != null) {
			// If a screen is opened, cancel the swap
			SwapManager.cancel();
			return;
		}

		final PlayerInventory inv = client.player.getInventory();
		if (!SwapManager.isSelectKeyDown()) {
			SwapManager.tryDoSwap(inv);
			return;
		}

		SwapManager.tryStartSwap();

		// Initialize render system for rendering hotbar
		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
//		RenderSystem.setShader(GameRenderer::getPositionTexShader);
//		RenderSystem.setShaderTexture(0, WIDGETS_TEXTURE);

		// Render hotbar selector
		final InGameHud hud = (InGameHud) (Object) this;
		final int xMid = context.getScaledWindowWidth() / 2;
		if (SwapManager.getCurrentRow() != 0) {
			final int hotbarX = xMid - 92 + inv.selectedSlot * 20;
			final int hotbarY = context.getScaledWindowHeight() - (SwapManager.ROW_COUNT - SwapManager.getCurrentRow() + 1) * HEIGHT - 1;
//			hud.drawTexture(matrices, hotbarX, hotbarY, 0, HEIGHT, WIDTH, HEIGHT + 2);

			context.drawGuiTexture(HOTBAR_SELECTION_TEXTURE, hotbarX, hotbarY, WIDTH, HEIGHT);
//			context.drawTexture(WIDGETS_TEXTURE, hotbarX, hotbarY, 0, HEIGHT, WIDTH, HEIGHT + 2);

//			context.getMatrices().push();
//			context.getMatrices().translate(0.0f, 0.0f, -90.0f);
//			context.drawTexture(WIDGETS_TEXTURE, i - 91, this.scaledHeight - 22, 0, 0, 182, 22);
//			context.drawTexture(WIDGETS_TEXTURE, i - 91 - 1 + client.player.getInventory().selectedSlot * 20, this.scaledHeight - 22 - 1, 0, 22, 24, 22);
		}



		// Render inventory items. Row 0 is the hotbar
		for (int row = 1; row < SwapManager.ROW_COUNT; row++) {
			// The top rows come first
			final int slotHeight = SwapManager.ROW_COUNT - row;
			final ItemStack slotItem = inv.main.get(SwapManager.rowColToSlot(row, inv.selectedSlot));
			final int itemX = xMid - 88 + inv.selectedSlot * 20;
			final int itemY = context.getScaledWindowHeight() - 19 - (slotHeight * HEIGHT);
			invokeRenderHotbarItem(context, itemX, itemY, tickCounter, client.player, slotItem, row + 2);
		}

		// Return render system settings to what they were before the mixin
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
//		RenderSystem.setShaderTexture(0, DrawableHelper.GUI_ICONS_TEXTURE);
		RenderSystem.disableBlend();
	}

	// Prevent hotbar selector from rendering when a swap is in progress.
	// Simply drawing the selector higher up won't work because it'll be
	// underneath other hud elements, so the selector must be prevented from
	// drawing and be redrawn later instead.
	@Redirect(method = "renderHotbar", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V",
			ordinal = 1))
	public void preventRenderDefaultHotbarSelector(
			DrawContext context, Identifier texture, int x, int y, int width, int height
	) {
		if (SwapManager.getCurrentRow() == 0) context.drawGuiTexture(texture, x, y, width, height);
	}
}

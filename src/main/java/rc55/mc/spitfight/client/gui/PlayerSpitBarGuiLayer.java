package rc55.mc.spitfight.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import rc55.mc.spitfight.SpitFightConfig;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.SpitFightDataAttachmentTypes;

/**
 * 显示玩家口水量的hud条
 */
public final class PlayerSpitBarGuiLayer implements GuiLayer {
    public static final Identifier ID = Utils.Id.mod("spit_bar");
    public static final PlayerSpitBarGuiLayer INSTANCE = new PlayerSpitBarGuiLayer(ID);

    private final Identifier id;
    private PlayerSpitBarGuiLayer(Identifier id) {
        this.id = id;
    }

    public static final Identifier BAR_TEXTURE_ID = Utils.Id.texture("gui/spit_bar");
    public static final int BAR_WIDTH = 182;
    public static final int BAR_HEIGHT = 5;

    public Identifier getId() {
        return id;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        final var player = Minecraft.getInstance().player;
        if (Minecraft.getInstance().options.hideGui || player == null || player.isCreative() || player.isSpectator()) return;
        final var data = player.getData(SpitFightDataAttachmentTypes.PLAYER_SPIT_DATA);
        //仅在范围内渲染
        if (!data.isInRange()) return;

        final int spitCount = data.getSpitCount();
        final int maxSpitCount = SpitFightConfig.PLAYER_SPIT_CAPACITY.getAsInt();

        final int middleX = guiGraphics.guiWidth() / 2;

        final int y = guiGraphics.guiHeight() - Math.max(Minecraft.getInstance().gui.leftHeight, Minecraft.getInstance().gui.rightHeight);
        final var matrices = guiGraphics.pose();

        //让物品名字高于口水条渲染
        Minecraft.getInstance().gui.leftHeight += 12;

        matrices.pushMatrix();

        //背景
        matrices.pushMatrix();
        matrices.translate(middleX - BAR_WIDTH / 2f, y);
        guiGraphics.blit(BAR_TEXTURE_ID, 0, 0, BAR_WIDTH, BAR_HEIGHT, 0f, 1f, 0f, 0.5f);

        //进度条
        matrices.pushMatrix();
        final float progress = (float) spitCount / maxSpitCount;
        matrices.scale(progress, 1f);
        guiGraphics.blit(BAR_TEXTURE_ID, 0, 0, BAR_WIDTH, BAR_HEIGHT, 0f, progress, 0.5f, 1f);
        matrices.popMatrix();

        matrices.popMatrix();

        //文字
        guiGraphics.textRenderer().accept(
                TextAlignment.CENTER, middleX, y - 2,
                Utils.Translate.plain(String.format("%d / %d", spitCount, maxSpitCount))
        );
        matrices.popMatrix();
    }

    public void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_LEVEL, this.getId(), this);
    }
}

package rc55.mc.spitfight.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import rc55.mc.spitfight.api.Utils;

public final class SpitToFaceEffectGuiLayer implements GuiLayer {
    public static final Identifier ID = Utils.Id.mod("to_face_effect");
    public static final SpitToFaceEffectGuiLayer INSTANCE = new SpitToFaceEffectGuiLayer(ID);

    private final Identifier id;
    private SpitToFaceEffectGuiLayer(Identifier id) {
        this.id = id;
    }

    public Identifier getId() {
        return id;
    }

    private int counter = -1;

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        if (Minecraft.getInstance().player == null || --this.counter < 0) {
            this.reset();
            return;
        }
        // TODO: 命中脸部特效
        //guiGraphics.blit(Utils.Id.of("textures/gui/to_face_overlay.png"), 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), 0, 0, 32, 32);
    }

    public void onSpitToFace() {
        this.counter = 100;
    }

    public void reset() {
        this.counter = -1;
    }

    public void register(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CHAT, this.getId(), this);
    }
}

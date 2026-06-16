package rc55.mc.spitfight.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import rc55.mc.spitfight.api.Utils;

import java.util.concurrent.atomic.AtomicInteger;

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

    public static final AtomicInteger COUNTER = new AtomicInteger(0);

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        if (Minecraft.getInstance().player == null || COUNTER.addAndGet(-1) < 0) {
            reset();
            return;
        }

        final var matrices = guiGraphics.pose();
        // TODO: 命中脸部特效
        matrices.pushMatrix();
        guiGraphics.blit(Utils.Id.texture("gui/to_face_overlay"), 0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), 0f, 1f, 0f, 1f);
        matrices.popMatrix();
    }

    public static void onSpitToFace(int strength) {
        COUNTER.set(Math.clamp(strength, 20, 100));
    }

    public static void reset() {
        COUNTER.set(0);
    }

    public void register(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CHAT, this.getId(), this);
    }
}

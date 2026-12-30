package dev.facecensor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.Random;

public class FaceCensor implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addFirst(Identifier.fromNamespaceAndPath("facecensor", "faces"), this::render);
    }

    private void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.INSTANCE.enabled || mc.level == null || mc.player == null) return;

        float tick = delta.getGameTimeDeltaPartialTick(false);
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 cam = camera.position();
        Quaternionf inverse = new Quaternionf(camera.rotation()).conjugate();
        Vector3f up = new Vector3f(0, 0.25f, 0).rotate(camera.rotation());

        for (Player p : mc.level.players()) {
            if (p == mc.player && mc.options.getCameraType().isFirstPerson()) continue;
            if (p.isInvisible() || p.isSpectator()) continue;
            if (p != mc.player && !mc.player.hasLineOfSight(p)) continue;

            Vec3 head = p.getEyePosition(tick);
            Vector3f view = new Vector3f((float) (head.x - cam.x), (float) (head.y - cam.y),
                    (float) (head.z - cam.z)).rotate(inverse);
            if (view.z > -0.3f) continue; // behind the camera

            Vec3 a = mc.gameRenderer.projectPointToScreen(head);
            Vec3 b = mc.gameRenderer.projectPointToScreen(head.add(up.x, up.y, up.z));
            int x = (int) ((a.x + 1) * 0.5 * g.guiWidth());
            int y = (int) ((1 - a.y) * 0.5 * g.guiHeight());
            int r = Math.max(2, (int) Math.ceil(Math.abs(b.y - a.y) * 0.5 * g.guiHeight()));

            switch (Config.INSTANCE.mode) {
                case BAR -> g.fill(x - r * 5 / 4, y - r / 4, x + r * 5 / 4, y + r / 3 + 1, 0xFF000000);
                case GLITCH -> glitch(g, x, y, r, p.getId());
                case BLUR -> mosaic(g, x, y, r, p.getId());
            }
        }
    }

    private void glitch(GuiGraphics g, int x, int y, int r, int id) {
        long frame = (System.currentTimeMillis() / 150) % 2;
        Random random = new Random(id * 31L + frame);
        g.fill(x - r * 3 / 4, y - r * 3 / 4, x + r * 3 / 4, y + r * 3 / 4, 0xFF000000);
        int rows = 14;
        for (int i = 0; i < rows; i++) {
            int top = y - r + i * 2 * r / rows;
            int bottom = Math.max(top + 1, y - r + (i + 1) * 2 * r / rows);
            int left = x - (int) (r * (0.6 + random.nextFloat()));
            int right = x + (int) (r * (0.6 + random.nextFloat()));
            g.fill(left, top, right, bottom, 0xFF000000);
        }
    }

    private void mosaic(GuiGraphics g, int x, int y, int r, int id) {
        int[] colors = {0x8D6E5A, 0xA98470, 0x6F5546, 0xC09A82, 0x54443C};
        Random random = new Random(id);
        int cells = 6;
        for (int cx = 0; cx < cells; cx++) {
            for (int cy = 0; cy < cells; cy++) {
                boolean edge = cx == 0 || cy == 0 || cx == cells - 1 || cy == cells - 1;
                int color = (edge ? 0x99000000 : 0xFF000000) | colors[random.nextInt(colors.length)];
                g.fill(x - r + cx * 2 * r / cells, y - r + cy * 2 * r / cells,
                        x - r + (cx + 1) * 2 * r / cells, y - r + (cy + 1) * 2 * r / cells, color);
            }
        }
    }
}

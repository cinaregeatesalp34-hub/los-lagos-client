package com.loslagos.client.kozmetik;

import com.loslagos.client.MenuDunyasi;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.21.5 ve öncesi sürümü (GUI'de "resim içinde resim" çizici yok): oyuncu, vanilla envanter önizlemesinin yaptığı gibi
 * doğrudan GUI'ye çizilir. Ana menü karakteri (kimlik -2) ise arka plan resmini çeken oyun kamerasının perspektifiyle
 * ve resmin ışığına uyan renk tonuyla çizilir (1.21.6+ sürümlerindeki GuiEntityRenderer/PictureInPicture mixin'lerinin karşılığı).
 */
public final class Onizleme {
    private Onizleme() {}

    /** Önizleme kimliği → o önizlemede gösterilecek eşyalar (kategori → eşya). */
    public static final Map<Integer, Map<Kozmetik.Kategori, Kozmetik.Esya>> ESYALAR = new HashMap<>();
    private static final float D = 0.017453292f;

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, 0xF000F0);
    }

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, isik, 0f, 0f);
    }

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik, float kafaY, float kafaX) {
        PlayerRenderState s = new PlayerRenderState();
        s.skin = skin;
        s.id = id;
        s.scale = 1f;
        s.ageScale = 1f;
        s.pose = Pose.STANDING;
        s.boundingBoxWidth = 0.6f;
        s.boundingBoxHeight = 1.8f;
        s.eyeHeight = 1.62f;
        s.ageInTicks = zaman;
        s.bodyRot = 180f + donus;
        s.yRot = kafaY;
        s.xRot = kafaX;
        s.mainArm = HumanoidArm.RIGHT;
        s.attackArm = HumanoidArm.RIGHT;
        // 1.21.2-1.21.3: kol pozu durumda yok (modelde hesaplanır), eşya alanlarının adı farklı
        s.headItem = ItemStack.EMPTY;
        s.chestItem = ItemStack.EMPTY;
        s.legsItem = ItemStack.EMPTY;
        s.feetItem = ItemStack.EMPTY;
        s.rightHandItem = ItemStack.EMPTY;
        s.leftHandItem = ItemStack.EMPTY;
        s.showHat = s.showJacket = s.showLeftPants = s.showRightPants = s.showLeftSleeve = s.showRightSleeve = true;
        s.showCape = skin.capeTexture() != null;
        s.capeFlap = 0.15f + (float) Math.sin(zaman * 0.08f) * 0.1f;
        s.capeLean = 6f + (float) Math.sin(zaman * 0.05f) * 3f;
        s.capeLean2 = 0f;
        if (id == -2) {
            menuKarakteri(g, s, x0, y0, x1, y1);
            return;
        }
        Quaternionf don = new Quaternionf().rotateZ((float) Math.PI).mul(new Quaternionf().rotateX(egim * D));
        Vector3f kaydir = new Vector3f(0f, s.boundingBoxHeight / 2f + 0.0625f, 0f);
        // vanilla InventoryScreen.renderEntityInInventory ile aynı dönüşümler (1.21.6+ GuiEntityRenderer bunun aynısını dokuya yapar)
        g.flush(); // 1.21.2-1.21.3: drawSpecial önceki GUI çizimlerini boşaltmaz; yoksa kart zemini karakterin üstüne çizilir
        EntityRenderDispatcher d = Minecraft.getInstance().getEntityRenderDispatcher();
        g.pose().pushPose();
        g.pose().translate((x0 + x1) / 2f, (y0 + y1) / 2f, 50f);
        g.pose().scale(olcek, olcek, -olcek);
        g.pose().translate(kaydir.x, kaydir.y, kaydir.z);
        g.pose().mulPose(don);
        Lighting.setupForEntityInInventory();
        d.setRenderShadow(false);
        g.drawSpecial(tampon -> durumCiz(s, 0, 0, 0, g.pose(), tampon));
        d.setRenderShadow(true);
        g.pose().popPose();
        Lighting.setupFor3DItems();
    }

    /** Ana menü karakteri: arka plan resmini çeken kameranın konumu, açısı ve 70° perspektifiyle, ekranın tamamında. */
    private static void menuKarakteri(GuiGraphics g, PlayerRenderState a, int x0, int y0, int x1, int y1) {
        Minecraft mc = Minecraft.getInstance();
        g.flush();
        float W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        float oran = Math.max(W / 1920f, H / 1080f), bw = 1920 * oran, bh = 1080 * oran, bx = (W - bw) / 2, by = (H - bh) / 2;
        float kx = x0, ky = y0, kw = x1 - x0, kh = y1 - y0;
        // 1.21.6+ mixin'deki kutu projeksiyonunun aynısı, sonra kutunun NDC'si ekranın NDC'sine taşınır (orada kutu ayrı dokuya çizilir)
        Matrix4f p = new Matrix4f()
                .translation((kx + kw / 2) / W * 2 - 1, 1 - (ky + kh / 2) / H * 2, 0)
                .scale(kw / W, kh / H, 1)
                .translate(((bx + bw / 2) - (kx + kw / 2)) / (kw / 2), -((by + bh / 2) - (ky + kh / 2)) / (kh / 2), 0)
                .scale(bw / kw, bh / kh, 1)
                .perspective(70 * D, 1920f / 1080f, 0.05f, 64f);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(p, ProjectionType.PERSPECTIVE);
        Matrix4fStack mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        derinlikTemizle(mc);
        Lighting.setupLevel();
        int renk = com.loslagos.client.ekran.AnaMenu.karakterRengi();
        RenderSystem.setShaderColor(((renk >> 16) & 255) / 255f, ((renk >> 8) & 255) / 255f, (renk & 255) / 255f, 1f);

        Quaternionf kamera = new Quaternionf().rotationYXZ((float) Math.PI - MenuDunyasi.KYAW * D, -MenuDunyasi.KPITCH * D, 0f);
        PoseStack poz = new PoseStack();
        poz.mulPose(kamera.conjugate(new Quaternionf()));
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        d.overrideCameraOrientation(kamera);
        d.setRenderShadow(false);
        MultiBufferSource.BufferSource tampon = mc.renderBuffers().bufferSource();
        durumCiz(a, MenuDunyasi.OX - MenuDunyasi.KX, MenuDunyasi.OY - MenuDunyasi.KY, MenuDunyasi.OZ - MenuDunyasi.KZ, poz, tampon);
        tampon.endBatch();
        d.setRenderShadow(true);

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        derinlikTemizle(mc);
        mv.popMatrix();
        RenderSystem.restoreProjectionMatrix();
        Lighting.setupFor3DItems();
    }

    private static void derinlikTemizle(Minecraft mc) {
        RenderSystem.clear(256); // GL_DEPTH_BUFFER_BIT
    }

    /** 1.21.2-1.21.4'te dispatcher.render(state) yok: oyuncu çizicisini skin modeline göre seçip durumu doğrudan çizer. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void durumCiz(PlayerRenderState s, double x, double y, double z, PoseStack ps, MultiBufferSource tampon) {
        var cizici = (net.minecraft.client.renderer.entity.EntityRenderer) ((com.loslagos.client.mixin.EntityRenderDispatcherErisim) Minecraft.getInstance().getEntityRenderDispatcher())
                .loslagos$oyuncuCizicileri().get(s.skin.model());
        if (cizici == null) return;
        ps.pushPose();
        ps.translate(x, y, z);
        cizici.render(s, ps, tampon, 0xF000F0);
        ps.popPose();
    }
}

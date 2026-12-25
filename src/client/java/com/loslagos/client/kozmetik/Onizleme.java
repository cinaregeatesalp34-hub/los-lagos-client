package com.loslagos.client.kozmetik;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Menülerde 3D oyuncu önizlemesi: gerçek oyuncu çizicisini (katmanlar, pelerin, kozmetikler dahil)
 * sahte bir render durumuyla çağırır. id < 0 olan durumlar için giyilecek eşyalar ESYALAR'da tutulur.
 */
public final class Onizleme {
    private Onizleme() {}

    /** Önizleme kimliği → o önizlemede gösterilecek eşyalar (kategori → eşya). */
    public static final Map<Integer, Map<Kozmetik.Kategori, Kozmetik.Esya>> ESYALAR = new HashMap<>();

    /**
     * GUI koordinatlarında (pose ölçeksiz) bir kutuya oyuncuyu çizer.
     * @param donus 0 = yüzü bize dönük, 180 = sırtı bize dönük
     */
    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, 0xF000F0);
    }

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, isik, 0f, 0f);
    }

    /** kafaY/kafaX: başın gövdeye göre sağa-sola ve yukarı-aşağı açısı (derece). */
    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik, float kafaY, float kafaX) {
        AvatarRenderState s = new AvatarRenderState();
        s.entityType = EntityType.PLAYER;
        s.skin = skin;
        s.id = id;
        s.lightCoords = isik;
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
        s.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        s.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        s.rightHandItemStack = ItemStack.EMPTY;
        s.leftHandItemStack = ItemStack.EMPTY;
        s.headEquipment = ItemStack.EMPTY;
        s.chestEquipment = ItemStack.EMPTY;
        s.legsEquipment = ItemStack.EMPTY;
        s.feetEquipment = ItemStack.EMPTY;
        s.showHat = s.showJacket = s.showLeftPants = s.showRightPants = s.showLeftSleeve = s.showRightSleeve = true;
        s.showCape = skin.cape() != null;
        s.capeFlap = 0.15f + (float) Math.sin(zaman * 0.08f) * 0.1f;
        s.capeLean = 6f + (float) Math.sin(zaman * 0.05f) * 3f;
        s.capeLean2 = 0f;
        Quaternionf don = new Quaternionf().rotateZ((float) Math.PI).mul(new Quaternionf().rotateX(egim * 0.017453292f));
        Vector3f kaydir = new Vector3f(0f, s.boundingBoxHeight / 2f + 0.0625f, 0f);
        g.submitEntityRenderState(s, olcek, kaydir, don, null, x0, y0, x1, y1);
    }
}

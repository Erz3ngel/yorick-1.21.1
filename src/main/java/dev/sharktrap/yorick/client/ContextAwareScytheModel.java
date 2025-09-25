package dev.sharktrap.yorick.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Environment(EnvType.CLIENT)
public class ContextAwareScytheModel implements BakedModel {
    private final BakedModel handheldModel;
    private BakedModel inventoryModel;
    private boolean inventoryModelLoaded = false;

    public ContextAwareScytheModel(BakedModel handheldModel, BakedModel inventoryModel) {
        this.handheldModel = handheldModel;
        this.inventoryModel = inventoryModel;
    }

    private BakedModel getCurrentModel() {
        // Try to detect if we're in GUI context
        MinecraftClient client = MinecraftClient.getInstance();

        // Load inventory model if not already loaded
        if (!inventoryModelLoaded && inventoryModel == null) {
            try {
                if (client != null && client.getBakedModelManager() != null) {
                    ModelIdentifier inventoryId = new ModelIdentifier(Identifier.of("yorick", "scythe_inventory_display"), "inventory");
                    inventoryModel = client.getBakedModelManager().getModel(inventoryId);
                    System.out.println("Dynamically loaded inventory model: " + (inventoryModel != null));
                }
            } catch (Exception e) {
                System.out.println("Could not dynamically load inventory model: " + e.getMessage());
            }
            inventoryModelLoaded = true;
        }

        // Check if we're currently rendering a GUI (inventory screen is open)
        if (client.currentScreen != null) {
            System.out.println("GUI context detected - using inventory model");
            return inventoryModel != null ? inventoryModel : handheldModel;
        }

        System.out.println("Non-GUI context - using handheld model");
        return handheldModel;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable net.minecraft.block.BlockState state, @Nullable Direction face, Random random) {
        return getCurrentModel().getQuads(state, face, random);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return getCurrentModel().useAmbientOcclusion();
    }

    @Override
    public boolean hasDepth() {
        return getCurrentModel().hasDepth();
    }

    @Override
    public boolean isSideLit() {
        return getCurrentModel().isSideLit();
    }

    @Override
    public boolean isBuiltin() {
        return false;
    }

    @Override
    public Sprite getParticleSprite() {
        return getCurrentModel().getParticleSprite();
    }

    @Override
    public ModelTransformation getTransformation() {
        return getCurrentModel().getTransformation();
    }

    @Override
    public ModelOverrideList getOverrides() {
        return getCurrentModel().getOverrides();
    }
}
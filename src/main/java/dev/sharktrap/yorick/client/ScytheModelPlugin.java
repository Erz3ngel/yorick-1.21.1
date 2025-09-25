package dev.sharktrap.yorick.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ScytheModelPlugin implements ModelLoadingPlugin {

    @Override
    public void onInitializeModelLoader(Context pluginContext) {
        System.out.println("=== SCYTHE MODEL PLUGIN INITIALIZING ===");

        // Modify the scythe model after it's baked
        pluginContext.modifyModelAfterBake().register(ModelModifier.WRAP_PHASE, (model, context) -> {
            // Check if this is our scythe model using the topLevelId
            ModelIdentifier modelId = context.topLevelId();
            if (modelId != null &&
                    modelId.id().getNamespace().equals("yorick") &&
                    modelId.id().getPath().equals("scythe")) {
                System.out.println("Found scythe model, wrapping with context-aware model...");

                // Try to get the inventory model - we'll load it later when the model manager is available
                return new ContextAwareScytheModel(model, null); // Pass null for now, will be loaded dynamically
            }
            return model;
        });

        System.out.println("=== SCYTHE MODEL PLUGIN INITIALIZED ===");
    }
}
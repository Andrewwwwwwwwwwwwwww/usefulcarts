package net.jmb19905.niftycarts.client.renderer.texture;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public class AssembledTextureFactory {
    // the texture manager never closes external textures, so the ones from the last reload are kept here
    private static final Object2ObjectMap<Identifier, TextureResources> UPLOADED = new Object2ObjectOpenHashMap<>();

    private final Object2ObjectMap<Identifier, AssembledTexture> textures = new Object2ObjectOpenHashMap<>();

    public AssembledTextureFactory add(AssembledTexture texture) {
        this.textures.put(texture.getId(), texture);
        return this;
    }

    public void bake() {
        final Minecraft mc = Minecraft.getInstance();
        final ResourceManager resources = mc.getResourceManager();
        final TextureManager textures = mc.getTextureManager();
        final AtlasManager sprites = mc.getAtlasManager();
        Object2ObjectMaps.fastForEach(this.textures, e -> {
            final TextureResources previous;
            if (resources.getResource(e.getKey()).isPresent()) {
                textures.release(e.getKey());
                previous = UPLOADED.remove(e.getKey());
            } else {
                final TextureResources texture = e.getValue().assemble(sprites);
                textures.registerProvider(e.getKey(), new ExternalTextureProvider(texture));
                previous = UPLOADED.put(e.getKey(), texture);
            }
            if (previous != null) previous.close();
        });
    }
}

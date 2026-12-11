package dev.gigaherz.enderthing.client;

import com.mojang.serialization.MapCodec;
import dev.gigaherz.enderthing.Enderthing;
import dev.gigaherz.enderthing.KeyUtils;
import dev.gigaherz.enderthing.gui.KeyScreen;
import dev.gigaherz.enderthing.gui.PasscodeScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(dist = Dist.CLIENT, value = Enderthing.MODID)
public class EnderthingClient
{
    private static final DependentDeferredRegister.MenuScreen
            SCREENS = DependentDeferredRegister.createMenuScreens(Enderthing.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers
            BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(Enderthing.MODID);
    private static final DeferredRegister<MapCodec<? extends ItemTintSource>>
            ITEM_TINT_SOURCE_TYPES = DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Enderthing.MODID);
    private static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>>
            SPECIAL_MODEL_RENDERER_TYPES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Enderthing.MODID);

    static
    {
        SCREENS.registerScreen(Enderthing.KEY_CONTAINER, KeyScreen::new);
        SCREENS.registerScreen(Enderthing.PASSCODE_CONTAINER, PasscodeScreen::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(Enderthing.KEY_CHEST_BLOCK_ENTITY, EnderKeyChestRenderer::new);
        ITEM_TINT_SOURCE_TYPES.register("key_color", () -> KeyColor.CODEC);
        SPECIAL_MODEL_RENDERER_TYPES.register("key_chest", () -> EnderKeyChestSpecialRenderer.Unbaked.CODEC);
    }

    public EnderthingClient(IEventBus modBus)
    {
        SCREENS.register(modBus);
        BLOCK_ENTITY_RENDERERS.register(modBus);
        ITEM_TINT_SOURCE_TYPES.register(modBus);
        SPECIAL_MODEL_RENDERER_TYPES.register(modBus);

        modBus.addListener(this::itemDecorations);
    }

    private static final SpriteId BASE_PUBLIC = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_public"));
    private static final SpriteId BASE_PRIVATE = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_private"));
    private static final SpriteId BASE_BOUND = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_bound"));
    private static final SpriteId LAYER1 = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_layer1"));
    private static final SpriteId LAYER2 = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_layer2"));
    private static final SpriteId LAYER3 = new SpriteId(TextureAtlas.LOCATION_ITEMS, Enderthing.location("item/lock_layer3"));

    private void itemDecorations(RegisterItemDecorationsEvent event)
    {
        event.register(Enderthing.KEY_CHEST.get(), (guiGraphics, font, stack, xOffset, yOffset) -> {
            var key = KeyUtils.getKey(stack);
            var priv = KeyUtils.isPrivate(stack);
            var bound = KeyUtils.getBound(stack);

            var baseMat = (priv ? (bound != null ? BASE_BOUND : BASE_PRIVATE) : BASE_PUBLIC);

            var baseSprite = Minecraft.getInstance().getAtlasManager().get(baseMat);
            var layer1Sprite = Minecraft.getInstance().getAtlasManager().get(LAYER1);
            var layer2Sprite = Minecraft.getInstance().getAtlasManager().get(LAYER2);
            var layer3Sprite = Minecraft.getInstance().getAtlasManager().get(LAYER3);

            xOffset += 2;
            yOffset -= 7;

            guiGraphics.blitSprite(GuiPipeline.TEXTURED, baseSprite, xOffset, yOffset, 16, 16, -1);
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, layer1Sprite, xOffset, yOffset, 16, 16, key < 0 ? 0xFF000000 : KeyColor.getLayerColor(key, 1));
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, layer2Sprite, xOffset, yOffset, 16, 16, key < 0 ? 0xFF000000 : KeyColor.getLayerColor(key, 2));
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, layer3Sprite, xOffset, yOffset, 16, 16, key < 0 ? 0xFF000000 : KeyColor.getLayerColor(key, 3));
        });
    }
}

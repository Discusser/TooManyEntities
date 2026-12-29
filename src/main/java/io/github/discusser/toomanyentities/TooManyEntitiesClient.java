package io.github.discusser.toomanyentities;

import io.github.discusser.toomanyentities.client.TooManyEntitiesKeys;
import io.github.discusser.toomanyentities.config.MapGuiProvider;
import io.github.discusser.toomanyentities.config.TooManyEntitiesConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.gui.registry.GuiRegistry;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;


@Mod(value = TooManyEntitiesClient.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = TooManyEntitiesClient.MODID, value = Dist.CLIENT)
public class TooManyEntitiesClient {
    public static final String MODID = "too_many_entities";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final HashMap<String, Integer> toRenderCount = new HashMap<>();
    public static final HashMap<String, Integer> renderedCount = new HashMap<>();
    public static boolean modEnabled = true;

    public TooManyEntitiesClient(ModContainer container) {
//        container.registerConfig(ModConfig.Type.CLIENT, TooManyEntitiesConfig.SPEC);

        AutoConfig.register(TooManyEntitiesConfig.class, GsonConfigSerializer::new);
        GuiRegistry registry = AutoConfigClient.getGuiRegistry(TooManyEntitiesConfig.class);
        registry.registerPredicateProvider(new MapGuiProvider(), field -> Map.class.isAssignableFrom(field.getType()));
        TooManyEntitiesConfig.instance = AutoConfig.getConfigHolder(TooManyEntitiesConfig.class).getConfig();
        TooManyEntitiesConfig.populateEntityMaxCounts();

        container.registerExtensionPoint(IConfigScreenFactory.class,
                (_, screen) -> AutoConfigClient.getConfigScreen(TooManyEntitiesConfig.class, screen).get());
    }

    public static int getMaxCountForEntity(EntityType<?> type) {
        TooManyEntitiesConfig cfg = TooManyEntitiesConfig.instance;
        String key = type.getDescriptionId();
        int maxCount = cfg.entityMaxCounts.getOrDefault(key, 0);
        if (maxCount != 0) {
            return maxCount;
        }

        boolean isPassive = type.getCategory() != MobCategory.MONSTER;
        if (isPassive && cfg.applyMaxPassiveCount) {
            return cfg.maxPassiveCount;
        } else if (!isPassive && cfg.applyMaxHostileCount) {
            return cfg.maxHostileCount;
        } else if (cfg.applyMaxEntityCount) {
            return cfg.maxEntityCount;
        }

        return 0;
    }

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.register(TooManyEntitiesKeys.KEY_TOGGLE_MOD.get());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (TooManyEntitiesKeys.KEY_TOGGLE_MOD.get().consumeClick()) {
            modEnabled = !modEnabled;
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                String key = "text.too_many_entities.mod_" + (modEnabled ? "enabled" : "disabled");
                player.sendSystemMessage(Component.translatable(key)
                        .setStyle(Style.EMPTY.withColor(modEnabled ? ChatFormatting.GREEN : ChatFormatting.RED)));
            }
        }
    }

    @SubscribeEvent
    public static void onConfigLoad(ModConfigEvent.Loading event) {
        TooManyEntitiesConfig.populateEntityMaxCounts();
    }
}

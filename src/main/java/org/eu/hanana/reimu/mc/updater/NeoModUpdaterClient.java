package org.eu.hanana.reimu.mc.updater;

import com.terraformersmc.mod_menu.gui.widget.ModListWidget;
import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.VersionChecker;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.ModListScreen;
import net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion;
import org.eu.hanana.reimu.mc.updater.core.NeoForgeModInfoProvider;
import org.eu.hanana.reimu.mc.updater.screen.ScreenModUpdateList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = NeoModUpdater.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = NeoModUpdater.MODID, value = Dist.CLIENT)
public class NeoModUpdaterClient {
    private static final ResourceLocation VERSION_CHECK_ICONS = ResourceLocation.withDefaultNamespace("icon/trial_available");
    public NeoModUpdaterClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        NeoModUpdater.LOGGER.info("HELLO FROM CLIENT SETUP");
        NeoModUpdater.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
    @SubscribeEvent
    public static void onScreenOpenedPre(ScreenEvent.Init.Pre event){
        if (event.getScreen() instanceof TitleScreen titleScreen){
            SpriteIconButton mucBtn = new SpriteIconButton.CenteredIcon.Builder(Component.translatable("btn.nuc.modupdates"), (button) -> {
                Minecraft.getInstance().setScreen(new ModListScreen(titleScreen));
            }, true).width(20).size(20,20).sprite(VERSION_CHECK_ICONS, 16, 16).build();
            int l = titleScreen.height / 4 + 32;
            mucBtn.setPosition(titleScreen.width / 2 + 104, l + 24 * 3);
            mucBtn.setSize(20,20);
            mucBtn.setTooltip(Tooltip.create(Component.translatable("btn.nuc.modupdates.tip",NeoForgeModInfoProvider.getModOutOfDate().size())));

            if (!NeoForgeModInfoProvider.getModOutOfDate().isEmpty())
                addRenderableWidget(titleScreen, mucBtn);
        }
    }
    @SneakyThrows
    @SubscribeEvent
    public static void onScreenOpenedPost(ScreenEvent.Init.Post event){
        if (event.getScreen() instanceof ModListScreen modListScreen){
            Field doneButton = ModListScreen.class.getDeclaredField("doneButton");
            doneButton.setAccessible(true);
            Button doneBtn = (Button) doneButton.get(modListScreen);
            doneBtn.setWidth(doneBtn.getWidth()-40);
            addRenderableWidget(modListScreen,Button.builder(Component.translatable("btn.nuc.check_now"), b -> {
                if (!NeoModUpdater.isChecking()|| Screen.hasShiftDown()) {
                    NeoModUpdater.neoforgeCheckUpdate();
                }else  {
                    modListScreen.getMinecraftInstance().getToasts().addToast(new SystemToast(new SystemToast.SystemToastId(),Component.translatable("mod.neoupdater.name"),Component.translatable("toast.nuc.running")));
                }
            }).bounds(doneBtn.getRight(), doneBtn.getY(), 40, 20).build());
        }
    }
    @SneakyThrows
    public static  <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(Screen screen, T widget) {
        Method addRenderableWidget = Screen.class.getDeclaredMethod("addRenderableWidget", GuiEventListener.class);
        addRenderableWidget.setAccessible(true);
        //noinspection unchecked
        return (T) addRenderableWidget.invoke(screen,widget);
    }
}

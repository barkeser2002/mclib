package mchorse.mclib.client;

import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.client.gui.framework.elements.utils.GuiInventoryElement;
import mchorse.mclib.client.gui.mclib.GuiAbstractDashboard;
import mchorse.mclib.client.gui.mclib.GuiDashboard;
import mchorse.mclib.config.values.ValueRL;
import mchorse.mclib.events.RemoveDashboardPanels;
import mchorse.mclib.permissions.McLibPermissions;
import mchorse.mclib.permissions.PermissionUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import org.lwjgl.input.Keyboard;

public class KeyboardHandler
{
    public KeyBinding dashboard;

    private int lastGuiScale = -1;

    public KeyboardHandler()
    {
        this.dashboard = new KeyBinding("key.mclib.dashboard", Keyboard.KEY_0, "key.mclib.category");

        ClientRegistry.registerKeyBinding(this.dashboard);
    }

    @SubscribeEvent
    public void onKeyboardInput(InputEvent.KeyInputEvent event)
    {
        if (this.dashboard.isPressed())
        {
            this.requestDashboard(GuiScreen.isCtrlKeyDown());
        }
    }

    /** The server may let only some of its players in ({@link mchorse.mclib.permissions.MenuAccess}) */
    private void requestDashboard(boolean config)
    {
        Minecraft mc = Minecraft.getMinecraft();

        if (!this.canAskServer(mc))
        {
            this.openDashboard(config);

            return;
        }

        PermissionUtils.hasPermission(mc.player, McLibPermissions.accessGui, (allowed) ->
        {
            if (mc.player == null || mc.currentScreen != null)
            {
                return;
            }

            if (allowed)
            {
                this.openDashboard(config);
            }
            else
            {
                mc.player.sendStatusMessage(new TextComponentTranslation("mclib.gui.config.restricted"), false);
            }
        });
    }

    private void openDashboard(boolean config)
    {
        GuiDashboard dashboard = GuiDashboard.get();

        Minecraft.getMinecraft().displayGuiScreen(dashboard);

        if (config)
        {
            dashboard.panels.setPanel(dashboard.config);
        }
    }

    /** A server without this version of McLib doesn't answer, or answers for operators only */
    private boolean canAskServer(Minecraft mc)
    {
        return !mc.isIntegratedServerRunning() && McLib.VERSION.equals(McLib.serverVersion);
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event)
    {
        McLib.serverVersion = null;
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event)
    {
        if (event.getGui() instanceof GuiBase)
        {
            if (this.lastGuiScale == -1)
            {
                this.lastGuiScale = Minecraft.getMinecraft().gameSettings.guiScale;

                int scale = McLib.userIntefaceScale.get();

                if (scale > 0)
                {
                    Minecraft.getMinecraft().gameSettings.guiScale = scale;
                }
            }
        }
        else
        {
            if (this.lastGuiScale != -1)
            {
                Minecraft.getMinecraft().gameSettings.guiScale = this.lastGuiScale;
                this.lastGuiScale = -1;
            }

            if (Minecraft.getMinecraft().world == null)
            {
                GuiDashboard.dashboard = null;
                ValueRL.picker = null;
                GuiInventoryElement.container = null;

                McLib.proxy.configs.resetServerValues();
                McLib.EVENT_BUS.post(new RemoveDashboardPanels());
            }
        }
    }
}
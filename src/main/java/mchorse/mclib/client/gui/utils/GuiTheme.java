package mchorse.mclib.client.gui.utils;

import mchorse.mclib.McLib;
import mchorse.mclib.client.gui.framework.GuiBase;
import mchorse.mclib.utils.ColorUtils;
import mchorse.mclib.utils.MathUtils;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Athena theme, the dark look shared by McLib, Metamorph, Blockbuster and Mappet
 *
 * Widgets ask {@link #isEnabled()} before drawing themselves, so when the theme is disabled
 * in the config (or for a screen, see {@link GuiBase#isThemed()}) they look the way they did
 * before. The surface colors are the same as Mappet's new look, and the accent color is
 * McLib's primary color, which by default follows the launcher's theme.
 */
@SideOnly(Side.CLIENT)
public class GuiTheme
{
    /** Navigation columns and bars with icons */
    public static final int NAV = 0xff151a20;

    /** Bars at the top of the screen */
    public static final int HEADER = 0xff141920;

    /** Behind the screen, slightly transparent so the world would be still visible */
    public static final int BACKGROUND = 0xe6101317;

    /** Panels over the 3D preview and side columns */
    public static final int PANEL = 0xe6131820;

    /** Context menus, tooltips and modals */
    public static final int POPUP = 0xf5181d25;

    /** Buttons */
    public static final int SURFACE = 0xff232a34;
    public static final int SURFACE_HOVER = 0xff2f3946;

    /** Input fields */
    public static final int INPUT = 0xff0d1116;

    public static final int BORDER = 0xff2b333e;
    public static final int BORDER_HOVER = 0xff465263;

    public static final int TEXT = 0xffe6e9ee;
    public static final int MUTED = 0xff96a0af;
    public static final int HOVER = 0x14ffffff;

    public static boolean isEnabled()
    {
        if (!McLib.enableTheme.get())
        {
            return false;
        }

        return GuiBase.getCurrent() == null || GuiBase.getCurrent().screen.isThemed();
    }

    /**
     * Accent color without alpha
     */
    public static int accent()
    {
        return McLib.primaryColor.get() & 0xffffff;
    }

    public static int withAlpha(int color, int alpha)
    {
        return MathUtils.clamp(alpha, 0, 255) << 24 | (color & 0xffffff);
    }

    /**
     * Pick themed color when the theme is enabled, or the original one otherwise
     */
    public static int pick(int themed, int original)
    {
        return isEnabled() ? themed : original;
    }

    /**
     * Mix two opaque colors
     */
    public static int mix(int a, int b, float x)
    {
        int red = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * x);
        int green = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * x);
        int blue = (int) ((a & 255) + ((b & 255) - (a & 255)) * x);

        return 0xff000000 | red << 16 | green << 8 | blue;
    }

    /**
     * Draw an area with one pixel border
     */
    public static void box(int left, int top, int right, int bottom, int background, int border)
    {
        Gui.drawRect(left, top, right, top + 1, border);
        Gui.drawRect(left, bottom - 1, right, bottom, border);
        Gui.drawRect(left, top + 1, left + 1, bottom - 1, border);
        Gui.drawRect(right - 1, top + 1, right, bottom - 1, border);
        Gui.drawRect(left + 1, top + 1, right - 1, bottom - 1, background);
    }

    public static void box(Area area, int background, int border)
    {
        box(area.x, area.y, area.ex(), area.ey(), background, border);
    }

    /**
     * Draw an input field, active field has accent colored border
     */
    public static void input(Area area, boolean hover, boolean active)
    {
        box(area, INPUT, active ? 0xff000000 | accent() : (hover ? BORDER_HOVER : BORDER));
    }

    /**
     * Draw button's background
     *
     * @param custom Button's own color, or -1 if it doesn't have any
     */
    public static void button(Area area, int custom, boolean hover)
    {
        if (custom < 0)
        {
            box(area, hover ? SURFACE_HOVER : SURFACE, hover ? 0xff000000 | accent() : BORDER);
        }
        else
        {
            /* Buttons which were colored on purpose (red for delete, etc.) stay recognizable */
            int color = mix(SURFACE, custom, hover ? 0.7F : 0.5F);

            box(area, color, mix(color, custom, 0.75F));
        }
    }

    /**
     * Draw a row in the list
     */
    public static void row(int left, int top, int right, int bottom, boolean hover, boolean selected)
    {
        if (selected)
        {
            Gui.drawRect(left, top, right, bottom, withAlpha(accent(), 0x55));
            Gui.drawRect(left, top, left + 2, bottom, 0xff000000 | accent());
        }
        else if (hover)
        {
            Gui.drawRect(left, top, right, bottom, HOVER);
        }
    }

    /**
     * Draw a bar at the top of the screen with a line beneath it
     */
    public static void header(int left, int top, int right, int bottom)
    {
        Gui.drawRect(left, top, right, bottom - 1, HEADER);
        Gui.drawRect(left, bottom - 1, right, bottom, BORDER);
    }

    /**
     * Text color for given background, so the text would be readable upon bright accent colors
     */
    public static int textOn(int background)
    {
        return ColorUtils.getLuminance(background) > 0.6F ? 0xff10141a : 0xffffffff;
    }

    /**
     * Cut the text with ellipsis if it doesn't fit
     */
    public static String trim(FontRenderer font, String text, int width)
    {
        if (text.isEmpty() || font.getStringWidth(text) <= width)
        {
            return text;
        }

        return font.trimStringToWidth(text, Math.max(0, width - font.getStringWidth("..."))) + "...";
    }
}

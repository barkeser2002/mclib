package mchorse.mclib.client.gui.framework.elements.context;

import net.minecraft.client.gui.Gui;
import mchorse.mclib.client.gui.utils.GuiTheme;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import net.minecraft.client.Minecraft;

public abstract class GuiContextMenu extends GuiElement
{
    public GuiContextMenu(Minecraft mc)
    {
        super(mc);

        this.hideTooltip();
    }

    /**
     * Set mouse coordiante
     *
     * In this method for subclasses, you should setup the resizer
     */
    public abstract void setMouse(GuiContext context);

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        if (!this.area.isInside(context))
        {
            this.removeFromParent();
        }

        return false;
    }

    @Override
    public void draw(GuiContext context)
    {
        if (GuiTheme.isEnabled())
        {
            /* The frame is outside of the area, so it wouldn't be covered by the options */
            Gui.drawRect(this.area.x - 1, this.area.y - 1, this.area.ex() + 1, this.area.ey() + 1, GuiTheme.BORDER_HOVER);
            this.area.draw(0xff000000 | GuiTheme.POPUP);
        }
        else
        {
            this.area.draw(0xff000000);
        }

        super.draw(context);
    }
}
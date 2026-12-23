package mchorse.mclib.client.gui.framework.elements.input;

import mchorse.mclib.client.gui.utils.GuiTheme;
import com.google.common.base.Predicate;
import mchorse.mclib.client.gui.framework.elements.utils.GuiContext;
import mchorse.mclib.client.gui.framework.elements.utils.GuiDraw;
import mchorse.mclib.client.gui.framework.elements.utils.ITextColoring;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.values.ValueString;
import mchorse.mclib.utils.Patterns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiPageButtonList.GuiResponder;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * GUI text element
 * 
 * This element is a wrapper for the text field class
 */
@SideOnly(Side.CLIENT)
public class GuiTextElement extends GuiBaseTextElement implements GuiResponder, ITextColoring
{
    private IKey placeholder;

    public static final Predicate<String> FILENAME_PREDICATE = (s) -> Patterns.FILENAME.matcher(s).find();

    public Consumer<String> callback;

    public GuiTextElement(Minecraft mc, ValueString value)
    {
        this(mc, value, null);
    }

    public GuiTextElement(Minecraft mc, ValueString value, Consumer<String> callback)
    {
        this(mc, callback == null ? value::set : (string) ->
        {
            value.set(string);
            callback.accept(string);
        });
        this.setText(value.get());
        this.tooltip(IKey.lang(value.getConfig().getValueLabelKey(value)));
    }

    public GuiTextElement(Minecraft mc, int maxLength, Consumer<String> callback)
    {
        this(mc, callback);
        this.field.setMaxStringLength(maxLength);
    }

    public GuiTextElement(Minecraft mc, Consumer<String> callback)
    {
        super(mc);

        this.field.setGuiResponder(this);
        this.callback = callback;

        this.flex().h(20);
    }

    public GuiTextElement filename()
    {
        return this.validator(FILENAME_PREDICATE);
    }

    public GuiTextElement validator(Predicate<String> validator)
    {
        this.field.setValidator(validator);

        return this;
    }

    /**
     * Text which is shown while the field is empty
     */
    public GuiTextElement placeholder(IKey placeholder)
    {
        this.placeholder = placeholder;

        return this;
    }

    public GuiTextElement background(boolean background)
    {
        this.field.setEnableBackgroundDrawing(background);
        this.resize();

        return this;
    }

    public void setText(String text)
    {
        if (text == null)
        {
            text = "";
        }

        this.field.setText(text);
        this.field.setCursorPositionZero();
    }

    @Override
    public void setEntryValue(int id, boolean value)
    {}

    @Override
    public void setEntryValue(int id, float value)
    {}

    @Override
    public void setEntryValue(int id, String value)
    {
        if (this.callback != null)
        {
            this.callback.accept(value);
        }
    }

    @Override
    public void setColor(int color, boolean shadow)
    {
        this.field.setTextColor(color);
    }

    @Override
    public void resize()
    {
        super.resize();

        this.field.x = this.area.x + 1;
        this.field.y = this.area.y + 1;
        this.field.width = this.area.w - 2;
        this.field.height = this.area.h - 2;

        if (!this.field.getEnableBackgroundDrawing())
        {
            this.field.x += 4;
            this.field.y += ((this.area.h - this.font.FONT_HEIGHT) / 2);
            this.field.width -= 8;
            this.field.height = this.font.FONT_HEIGHT;
        }
    }

    @Override
    public boolean mouseClicked(GuiContext context)
    {
        if (super.mouseClicked(context))
        {
            return true;
        }

        boolean wasFocused = this.field.isFocused();

        this.field.mouseClicked(context.mouseX, context.mouseY, context.mouseButton);

        if (wasFocused != this.field.isFocused())
        {
            context.focus(wasFocused ? null : this);
        }

        return context.mouseButton == 0 && this.area.isInside(context);
    }

    @Override
    public boolean keyTyped(GuiContext context)
    {
        if (this.isFocused())
        {
            if (context.keyCode == Keyboard.KEY_TAB)
            {
                context.focus(this, -1, GuiScreen.isShiftKeyDown() ? -1 : 1);

                return true;
            }
            else if (context.keyCode == Keyboard.KEY_ESCAPE)
            {
                context.unfocus();

                return true;
            }
        }

        return this.field.textboxKeyTyped(context.typedChar, context.keyCode) || super.keyTyped(context);
    }

    @Override
    public void draw(GuiContext context)
    {
        boolean background = this.field.getEnableBackgroundDrawing();

        if (background && GuiTheme.isEnabled())
        {
            GuiTheme.input(this.area, this.area.isInside(context), this.isFocused());

            /* The text itself is drawn by the vanilla field, but without its gray frame */
            int y = this.field.y;

            this.field.setEnableBackgroundDrawing(false);
            this.field.x += 4;
            this.field.y = this.area.my(this.font.FONT_HEIGHT - 1);
            this.field.width -= 8;
            this.field.drawTextBox();
            this.field.x -= 4;
            this.field.y = y;
            this.field.width += 8;
            this.field.setEnableBackgroundDrawing(true);
        }
        else
        {
            this.field.drawTextBox();
        }

        if (this.placeholder != null && !this.isFocused() && this.field.getText().isEmpty())
        {
            String text = GuiTheme.trim(this.font, this.placeholder.get(), this.area.w - 10);

            this.font.drawStringWithShadow(text, this.area.x + 5, this.area.my(this.font.FONT_HEIGHT - 1), GuiTheme.MUTED);
        }

        GuiDraw.drawLockedArea(this);

        super.draw(context);
    }
}
package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.screen.mod.ModMenuScreen;
import me.starletboh.lethe.client.screen.widgets.LTLogoButton;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    @Unique
    private static final int CUSTOM_PADDING = 6;
    @Unique
    private static int btnX = 0;
    @Unique
    private static int btnY = 0;
    @Unique
    private static int btnHeight = 0;

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "addNormalWidgets", at = @At("TAIL"))
    private void lethe$addModMenuButton(int y, int spacingY, CallbackInfoReturnable<Integer> cir) {
        Text multiplayerLabel = Text.translatable("menu.multiplayer");

        for (Element element : this.children()) {
            if (element instanceof ButtonWidget btn && btn.getMessage().equals(multiplayerLabel)) {
                btnX = btn.getX();
                btnY = btn.getY();
                btnHeight = btn.getHeight();
                break;
            }
        }

        this.addDrawableChild(
                new LTLogoButton(
                        btnX - CUSTOM_PADDING - 8 - 6,
                        btnY - (btnHeight / 2) + 10,
                        20,
                        20,
                        Text.empty(),
                        () -> LetheClient.setScreen(
                                new ModMenuScreen(
                                        GuiUtils.styled("Open the Lethe Menu"),
                                        LetheClient.getScreen()
                                )
                        )
                )
        );
    }
}
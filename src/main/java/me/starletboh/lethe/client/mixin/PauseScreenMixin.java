package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.screen.mod.ModMenuScreen;
import me.starletboh.lethe.client.screen.widgets.LTLogoButton;

import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class PauseScreenMixin extends Screen {

    @Shadow
    @Final
    private static Text SEND_FEEDBACK_TEXT;

    @Shadow
    @Final
    private static Text REPORT_BUGS_TEXT;

    @Unique
    private static final int LETHE_PADDING = 6;

    protected PauseScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void lethe$addModMenuButton(CallbackInfo ci) {

        int btnX = -1;
        int btnY = -1;
        int btnHeight = 0;

        for (Element element : this.children()) {
            if (element instanceof ButtonWidget btn) {
                Text message = btn.getMessage();

                if (message.equals(SEND_FEEDBACK_TEXT)
                        || message.equals(REPORT_BUGS_TEXT)) {

                    btnX = btn.getX();
                    btnY = btn.getY();
                    btnHeight = btn.getHeight();
                    break;
                }
            }
        }

        if (btnX == -1) {
            return;
        }

        this.addDrawableChild(
                new LTLogoButton(
                        btnX - LETHE_PADDING - 8 - 6,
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
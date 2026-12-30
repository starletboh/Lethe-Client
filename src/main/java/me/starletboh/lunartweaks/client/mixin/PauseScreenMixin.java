package me.starletboh.lunartweaks.client.mixin;



import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.screen.mod.ModMenuScreen;
import me.starletboh.lunartweaks.client.screen.widgets.LTLogoButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;

import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class PauseScreenMixin extends Screen {
    @Shadow
    @Final
    private static Component SEND_FEEDBACK;
    @Shadow
    @Final
    private static Component FEEDBACK_SUBSCREEN;




    @Unique
    private static int  customPadding = 6;
    @Unique
    private static int btnX = 0;
    @Unique
    private static int btnY = 0;
    @Unique
    private static int btnHeight = 0;


    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "createPauseMenu", at = @At(value = "TAIL"))
    private void createPauseMenu(CallbackInfo ci) {
        for(GuiEventListener guiEventListener: this.children()) {
            if(guiEventListener instanceof Button btn) {
                if (btn.getMessage() == SEND_FEEDBACK || btn.getMessage() == FEEDBACK_SUBSCREEN) {
                   btnX = btn.getX();
                   btnY = btn.getY();
                    btnHeight = btn.getHeight();

                }
            }
        }
        this.addRenderableWidget(
                new LTLogoButton(btnX - customPadding-8-6, btnY-(btnHeight/2)+10, 20, 20, Component.empty(),
                        () -> LunartweaksClient.MC.setScreen(
                                new ModMenuScreen(GuiUtils.styled("Open the LunarTweaks Menu"), LunartweaksClient.MC.screen)))

                );


    }
}

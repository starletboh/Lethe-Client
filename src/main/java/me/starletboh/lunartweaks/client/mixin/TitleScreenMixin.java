package me.starletboh.lunartweaks.client.mixin;


import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.screen.mod.ModMenuScreen;
import me.starletboh.lunartweaks.client.screen.widgets.LTLogoButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {





    @Unique
    private static int  customPadding = 6;
    @Unique
    private static int btnX = 0;
    @Unique
    private static int btnY = 0;
    @Unique
    private static int btnHeight = 0;


    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "createNormalMenuOptions", at = @At(value = "TAIL"))
    private void createNormalMenuOptions(int topPos, int spacing, CallbackInfoReturnable<Integer> cir) {
        for(GuiEventListener guiEventListener: this.children()) {
            if(guiEventListener instanceof Button btn) {
                if (btn.getMessage().equals(Component.translatable("menu.multiplayer"))) {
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

package me.flashyreese.mods.reeses_sodium_options.client.controlify;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.BuiltinActions;
import dev.isxander.controlify.api.contextual.ContextualDomain;
import dev.isxander.controlify.api.contextual.GuideInstance;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.gui.font.ActionGlyphs;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import dev.isxander.controlify.impl.gui.guide.GuideInstanceImpl;
import me.flashyreese.mods.reeses_sodium_options.client.config.ReeseSodiumOptionsConfig;
import me.flashyreese.mods.reeses_sodium_options.client.gui.SodiumVideoOptionsScreen;
import me.flashyreese.mods.reeses_sodium_options.client.gui.frame.tab.TabFrame;
import me.flashyreese.mods.reeses_sodium_options.client.gui.widget.FlatButtonWidget;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

final class RsoOptionsScreenBehaviour implements ScreenBehaviour {
    private static final int FOOTER_GUIDE_RIGHT_GAP = 8;
    private static final Component FOOTER_GUIDE_SEPARATOR = Component.literal("   ");

    private final ScreenContext<? extends SodiumVideoOptionsScreen> context;
    private final SodiumVideoOptionsScreen screen;
    private final GuideInstance<RsoOptionsGuideContext> guide;

    RsoOptionsScreenBehaviour(ScreenContext<? extends SodiumVideoOptionsScreen> context, ContextualDomain<RsoOptionsGuideContext> guideDomain) {
        this.context = context;
        this.screen = context.screen();
        this.guide = guideDomain.createGuideInstance(Minecraft.getInstance().font);
    }

    @Override
    public void handleNavigation(Controller controller, Runnable next) {
        if (this.context.isVirtualMouseEnabled()) {
            next.run();
            return;
        }

        this.navigate(controller, BuiltinActions.GUI_NAVI_RIGHT, ScreenDirection.RIGHT);
        this.navigate(controller, BuiltinActions.GUI_NAVI_LEFT, ScreenDirection.LEFT);
        this.navigate(controller, BuiltinActions.GUI_NAVI_UP, ScreenDirection.UP);
        this.navigate(controller, BuiltinActions.GUI_NAVI_DOWN, ScreenDirection.DOWN);

        boolean nextTab = consumePulses(controller, BuiltinActions.GUI_NEXT_TAB);
        boolean previousTab = consumePulses(controller, BuiltinActions.GUI_PREV_TAB);
        String previousTabKey = this.screen.rso$getSelectedTabKey();
        boolean handled = false;
        if (this.screen.getPrompt() == null) {
            if (nextTab) {
                handled = this.screen.rso$cycleTab(1);
            }
            if (previousTab) {
                handled = this.screen.rso$cycleTab(-1) || handled;
            }
        }

        if (handled) {
            this.screen.rso$afterControllerInput(previousTabKey);
        }
        next.run();
    }

    private void navigate(Controller controller, ActionAccessor action, ScreenDirection direction) {
        while (action.on(controller).pulse().consumePulse()) {
            Minecraft.getInstance().setLastInputType(InputType.KEYBOARD_ARROW);
            if (this.screen.rso$navigateController(direction)) {
                this.context.notifyNavigation(controller);
            }
        }
    }

    @Override
    public void handleInteraction(Controller controller, Runnable next) {
        if (this.context.isVirtualMouseEnabled()) {
            next.run();
            return;
        }

        String previousTabKey = this.screen.rso$getSelectedTabKey();
        boolean promptOpen = this.screen.getPrompt() != null;
        boolean handled = false;
        if (consumePulses(controller, BuiltinActions.GUI_ABSTRACT_ACTION_1) && !promptOpen) {
            handled = press(this.screen.rso$getApplyButton());
        }
        if (consumePulses(controller, BuiltinActions.GUI_ABSTRACT_ACTION_2) && !promptOpen) {
            handled = press(this.screen.rso$getUndoButton()) || handled;
        }
        if (consumePulses(controller, BuiltinActions.GUI_PRESS)) {
            if (this.screen.getPrompt() == null && this.context.tryOpenKeyboard(controller, this.screen.rso$getFocusedLeaf())) {
                return;
            }
            handled = this.screen.rso$handleControllerPress() || handled;
        }
        if (consumePulses(controller, BuiltinActions.GUI_BACK)) {
            handled = this.screen.rso$handleControllerBack() || handled;
        }

        if (handled) {
            this.screen.rso$afterControllerInput(previousTabKey);
        }
        next.run();
    }

    private static boolean consumePulses(Controller controller, ActionAccessor action) {
        return action.on(controller).pulse().consumeAllPulses();
    }

    @Override
    public void onWidgetRebuild(Runnable next) {
        next.run();
        this.decorateButton(this.screen.rso$getApplyButton(), BuiltinActions.GUI_ABSTRACT_ACTION_1);
        this.decorateButton(this.screen.rso$getUndoButton(), BuiltinActions.GUI_ABSTRACT_ACTION_2);
        this.decorateButton(this.screen.rso$getCloseButton(), BuiltinActions.GUI_BACK);

        if (this.context.inputMode().isController() && !this.context.isVirtualMouseEnabled()) {
            this.screen.rso$focusFirstOptionInSelectedTab();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, float tickDelta, Controller controller, Runnable next) {
        next.run();

        if (this.screen.getPrompt() != null || !ReeseSodiumOptionsConfig.config().isControllerGuides()
                || !shouldShowGuides(controller) || !(this.guide instanceof GuideInstanceImpl<?> resolvedGuide)) {
            return;
        }

        TabFrame tabFrame = this.screen.rso$getTabFrame();
        FlatButtonWidget closeButton = this.screen.rso$getCloseButton();
        if (tabFrame == null || closeButton == null) {
            return;
        }

        int x = tabFrame.getX();
        int firstButtonX = Math.min(closeButton.getX(),
                Math.min(buttonX(this.screen.rso$getApplyButton()), buttonX(this.screen.rso$getUndoButton())));
        int availableWidth = firstButtonX - x - FOOTER_GUIDE_RIGHT_GAP;
        if (availableWidth <= 0) {
            return;
        }

        this.guide.update(new RsoOptionsGuideContext(controller, this.screen));
        Font font = Minecraft.getInstance().font;
        Component footer = fitGuides(resolvedGuide, font, availableWidth);
        if (footer != null) {
            int y = closeButton.getCenterY() - font.lineHeight / 2;
            graphics.text(font, footer, x, y, 0xFFFFFFFF);
        }
    }

    private static @Nullable Component fitGuides(GuideInstanceImpl<?> guide, Font font, int availableWidth) {
        var footer = Component.empty();
        int separatorWidth = font.width(FOOTER_GUIDE_SEPARATOR);
        int usedWidth = 0;

        for (var side : List.of(guide.leftGuides(), guide.rightGuides())) {
            for (var line : side.lines()) {
                int gap = usedWidth == 0 ? 0 : separatorWidth;
                if (usedWidth + gap + line.width() > availableWidth) {
                    return usedWidth == 0 ? null : footer;
                }
                if (gap > 0) {
                    footer.append(FOOTER_GUIDE_SEPARATOR);
                }
                footer.append(line.text());
                usedWidth += gap + line.width();
            }
        }
        return usedWidth == 0 ? null : footer;
    }

    private static int buttonX(@Nullable FlatButtonWidget button) {
        return button == null ? Integer.MAX_VALUE : button.getX();
    }

    private static Optional<Component> actionGuide(Controller controller, ActionAccessor action, Component label) {
        return actionGlyph(controller, action).map(glyph -> Component.empty()
                .append(glyph)
                .append(CommonComponents.SPACE)
                .append(label));
    }

    private void decorateButton(@Nullable FlatButtonWidget button, ActionAccessor action) {
        if (button == null) {
            return;
        }

        button.setLabelDecorator(label -> ControlifyApi.get().getCurrentController()
                .filter(this::shouldShowGuides)
                .flatMap(controller -> actionGuide(controller, action, label))
                .orElse(label));
    }

    private static boolean press(@Nullable FlatButtonWidget button) {
        return button != null && button.tryPress();
    }

    private static Optional<Component> actionGlyph(Controller controller, ActionAccessor action) {
        return action.onOptional(controller)
                .filter(boundAction -> boundAction.primaryInput() != null)
                .map(boundAction -> ActionGlyphs.action(action));
    }

    private boolean shouldShowGuides(Controller controller) {
        return this.context.inputMode().isController()
                && controller instanceof ControllerImpl impl
                && impl.settings().generic.guide.showScreenGuides;
    }
}

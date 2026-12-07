package me.flashyreese.mods.reeses_sodium_options.client.controlify;

import dev.isxander.controlify.api.action.Action;
import dev.isxander.controlify.api.action.BuiltinActions;
import dev.isxander.controlify.api.contextual.Context;
import dev.isxander.controlify.api.contextual.ContextualStateSink;
import dev.isxander.controlify.api.contextual.GuideVerbosity;
import dev.isxander.controlify.api.controller.Controller;
import me.flashyreese.mods.reeses_sodium_options.client.gui.SodiumVideoOptionsScreen;
import me.flashyreese.mods.reeses_sodium_options.client.gui.control.ControlGuideProvider;
import me.flashyreese.mods.reeses_sodium_options.client.gui.frame.tab.TabFrame;
import net.minecraft.resources.Identifier;

record RsoOptionsGuideContext(Controller controller, SodiumVideoOptionsScreen screen) implements Context {
    static final Identifier ID = Identifier.fromNamespaceAndPath("reeses-sodium-options", "options");
    private static final Identifier MULTIPLE_TABS = ID.withPath("multiple_tabs");
    private static final Identifier RIGHT_NAVIGATION_BOUND = ID.withPath("right_navigation_bound");

    @Override
    public GuideVerbosity verbosity() {
        return this.controller.guideVerbosity();
    }

    void contribute(ContextualStateSink sink) {
        if (this.screen.rso$getFocusedLeaf() instanceof ControlGuideProvider provider) {
            var controlGuide = provider.controlGuide();
            if (controlGuide != null) {
                sink.contributeFact(controlGuide.factId());
            }
        }

        TabFrame tabFrame = this.screen.rso$getTabFrame();
        sink.contributeFact(MULTIPLE_TABS, tabFrame != null && tabFrame.getTabs().size() > 1);
        sink.contributeFact(RIGHT_NAVIGATION_BOUND, BuiltinActions.GUI_NAVI_RIGHT.onOptional(this.controller)
                .map(Action::primaryInput)
                .isPresent());
    }
}

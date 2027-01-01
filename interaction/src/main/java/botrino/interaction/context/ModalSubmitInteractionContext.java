/*
 * This file is part of the Botrino project and is licensed under the MIT license.
 *
 * Copyright (c) 2021 Alexandre Miranda
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package botrino.interaction.context;

import botrino.interaction.InteractionService;
import discord4j.core.event.domain.interaction.ModalSubmitInteractionEvent;
import discord4j.core.object.component.CheckboxAction;
import discord4j.core.object.component.CheckboxGroupAction;
import discord4j.core.object.component.RadioGroupAction;
import discord4j.core.object.entity.channel.MessageChannel;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Provides contextual information on a modal submit interaction.
 */
public class ModalSubmitInteractionContext extends ComponentInteractionContext {

    public ModalSubmitInteractionContext(InteractionService interactionService, Locale locale,
                                         ModalSubmitInteractionEvent event, MessageChannel channel) {
        super(interactionService, locale, event, channel);
    }

    @Override
    public ModalSubmitInteractionEvent event() {
        return (ModalSubmitInteractionEvent) super.event();
    }

    /**
     * Returns the selected value of the radio group with the given custom id, if present.
     *
     * @param customId the custom id of the radio group
     * @return the selected value, or empty if the component is absent
     */
    public Optional<String> getRadioValue(String customId) {
        return event().getComponents(RadioGroupAction.class).stream()
                .filter(component -> customId.equals(component.getCustomId()))
                .findFirst()
                .flatMap(RadioGroupAction::getValue);
    }

    /**
     * Returns the selected values of the checkbox group with the given custom id, if present.
     *
     * @param customId the custom id of the checkbox group
     * @return the selected values, or empty if the component is absent
     */
    public Optional<List<String>> getCheckboxGroupValues(String customId) {
        return event().getComponents(CheckboxGroupAction.class).stream()
                .filter(component -> customId.equals(component.getCustomId()))
                .findFirst()
                .flatMap(CheckboxGroupAction::getValues);
    }

    /**
     * Returns the checked state of the checkbox with the given custom id, if present.
     *
     * @param customId the custom id of the checkbox
     * @return the checked state, or empty if the component is absent
     */
    public Optional<Boolean> getCheckboxValue(String customId) {
        return event().getComponents(CheckboxAction.class).stream()
                .filter(component -> customId.equals(component.getCustomId()))
                .findFirst()
                .flatMap(CheckboxAction::getValue);
    }

    @Override
    public String toString() {
        return "ButtonInteractionContext{" +
                "locale=" + getLocale() + ", " +
                "event=" + event() + ", " +
                "channel=" + channel() + ", " +
                "user=" + user() +
                "}";
    }
}

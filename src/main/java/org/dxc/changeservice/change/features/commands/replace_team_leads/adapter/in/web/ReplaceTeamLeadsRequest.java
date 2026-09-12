package org.dxc.changeservice.change.features.commands.replace_team_leads.adapter.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Web request payload for replacing multiple rejected team lead assignments in bulk.
 */
public record ReplaceTeamLeadsRequest(
        @NotEmpty(message = "Replacements list must not be empty.")
        List<@Valid @NotNull(message = "Replacement item must not be null.") TeamLeadReplacementItem> replacements
) {
}

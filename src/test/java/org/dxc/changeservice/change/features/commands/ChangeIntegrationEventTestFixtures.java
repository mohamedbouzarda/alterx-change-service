package org.dxc.changeservice.change.features.commands;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;

import java.time.Instant;
import java.util.UUID;

public final class ChangeIntegrationEventTestFixtures {

    public static final UUID CHANGE_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID ACTION_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final ActionKey ACTION_KEY = ActionKey.of("CHG-202605-0001-ACT-01");
    public static final Instant OCCURRED_ON = Instant.parse("2026-05-20T10:15:30Z");
    public static final ChangeKey CHANGE_KEY = ChangeKey.of("CHG-202605-0001");
    public static final Title TITLE = Title.of("Replace payment gateway");
    public static final ChangeLeadId CHANGE_LEAD_ID = ChangeLeadId.of("change-lead-1");
    public static final TeamLeadId TEAM_LEAD_ID = TeamLeadId.of("team-lead-1");
    public static final RiskLevel RISK_LEVEL = RiskLevel.HIGH;
    public static final int RISK_SCORE = 12;
    public static final Probability PROBABILITY = Probability.POSSIBLE;
    public static final ImpactLevel IMPACT_LEVEL = ImpactLevel.MAJOR;

    private ChangeIntegrationEventTestFixtures() {
    }
}

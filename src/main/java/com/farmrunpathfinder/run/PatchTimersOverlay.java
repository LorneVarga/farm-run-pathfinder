package com.farmrunpathfinder.run;

import com.farmrunpathfinder.FarmRunPathfinderConfig;
import com.farmrunpathfinder.access.AccessChecker;
import com.farmrunpathfinder.settings.SettingsStore;
import com.farmrunpathfinder.tracking.PatchTimers;
import com.farmrunpathfinder.tracking.PatchTracker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.time.Instant;
import java.util.List;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

public class PatchTimersOverlay extends OverlayPanel
{
	private static final Color DUE = new Color(0x4C, 0xC1, 0x52);
	private static final Color HEADER = Color.WHITE;
	private static final Color DUE_COUNT = new Color(0xFF, 0x98, 0x1F);
	private static final Dimension SIZE = new Dimension(210, 0);

	private final FarmRunPathfinderConfig config;
	private final SettingsStore settings;
	private final AccessChecker accessChecker;
	private final PatchTracker patchTracker;

	@Inject
	PatchTimersOverlay(FarmRunPathfinderConfig config, SettingsStore settings, AccessChecker accessChecker,
		PatchTracker patchTracker)
	{
		this.config = config;
		this.settings = settings;
		this.accessChecker = accessChecker;
		this.patchTracker = patchTracker;
		setPosition(OverlayPosition.TOP_LEFT);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		panelComponent.setPreferredSize(SIZE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.patchTimersOverlay())
		{
			return null;
		}
		final List<PatchTimers.Group> groups = PatchTimers.groups(settings.getRunConfig(),
			accessChecker.getSnapshot(), patchTracker::predict, Instant.now().getEpochSecond());
		panelComponent.getChildren().add(TitleComponent.builder().text("Patch timers").build());
		if (groups.isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder().left("No patches selected").build());
			return super.render(graphics);
		}
		for (PatchTimers.Group group : groups)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left(group.getTitle())
				.right(group.getDue() + " of " + group.getTotal() + " due")
				.leftColor(HEADER)
				.rightColor(group.getDue() > 0 ? DUE : DUE_COUNT)
				.build());
			for (PatchTimers.Row row : group.getRows())
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left(row.getName())
					.right(row.getState())
					.leftColor(Color.WHITE)
					.rightColor(row.isDue() ? DUE : Color.WHITE)
					.build());
			}
		}
		return super.render(graphics);
	}
}

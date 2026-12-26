package com.farmrunpathfinder.ui;

import com.farmrunpathfinder.data.PatchType;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RunTypeNamesTest
{
	@Test
	public void everyRunTypeHasATickBoxName()
	{
		assertEquals(PatchType.values().length, RunPanel.SHORT_TYPE_NAMES.length);
	}
}

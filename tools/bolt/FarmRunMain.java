import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class FarmRunMain
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(com.farmrunpathfinder.FarmRunPathfinderPlugin.class);
		RuneLite.main(args);
	}
}

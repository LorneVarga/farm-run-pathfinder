import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Opens the RuneLite the official launcher downloaded, with Farm Run Pathfinder added. When RuneLite has a newer
 * version, opens the official launcher instead, which updates it; the next start has the plugin again.
 */
public class FarmRunLauncher
{
	public static void main(String[] args) throws Exception
	{
		System.setProperty("java.net.preferIPv4Stack", "true");
		final Path self = Paths.get(FarmRunLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		final Path home = Files.isDirectory(self.resolveSibling(".runelite")) ? self.getParent()
			: Paths.get(System.getProperty("user.home"));
		final Path rl = home.resolve(".runelite");
		final Path official = home.resolve("runelite.jar");
		final String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
		if (Files.exists(official) && outdated(rl.resolve("repository2")))
		{
			System.out.println("RuneLite has an update: opening the official launcher, without Farm Run Pathfinder this once");
			run(new ArrayList<>(Arrays.asList(java, "-Duser.home=" + home, "-Dapp.user.home=" + home, "-jar",
				official.toString())), args);
		}
		final Map<String, Path> newest = new TreeMap<>();
		final Pattern version = Pattern.compile("^(.+?)-(\\d[^/]*?)((?:-natives-linux|-runtime|-jre|-no_aop)?)\\.jar$");
		try (Stream<Path> jars = Files.list(rl.resolve("repository2")))
		{
			for (Path jar : jars.filter(p -> p.toString().endsWith(".jar")).collect(Collectors.toList()))
			{
				final Matcher m = version.matcher(jar.getFileName().toString());
				final String key = m.matches() ? m.group(1) + m.group(3) : jar.getFileName().toString();
				newest.merge(key, jar, (a, b) -> a.toFile().lastModified() >= b.toFile().lastModified() ? a : b);
			}
		}
		if (!newest.containsKey("client"))
		{
			throw new IllegalStateException("No RuneLite in " + rl + ": open it once with the official launcher");
		}
		final List<String> cp = new ArrayList<>();
		cp.add(self.toString());
		newest.values().forEach(p -> cp.add(p.toString()));
		final List<String> cmd = new ArrayList<>(Arrays.asList(
			java, "-cp", String.join(File.pathSeparator, cp),
			"-ea:net.runelite.client.externalplugins.ExternalPluginManager", "-XX:+DisableAttachMechanism", "-Xmx768m", "-Xss2m", "-XX:CompileThreshold=1500", "--add-opens=java.base/java.net=ALL-UNNAMED",
			"--add-opens=java.base/java.io=ALL-UNNAMED", "-Dsun.java2d.dpiaware=true", "-Dsun.java2d.uiScale=2.0",
			"-Dsun.java2d.opengl=false", "-Duser.home=" + home, "FarmRunMain"));
		run(cmd, args);
	}

	private static void run(List<String> command, String[] args) throws Exception
	{
		command.addAll(Arrays.asList(args));
		System.exit(new ProcessBuilder(command).inheritIO().start().waitFor());
	}

	/** RuneLite's list of files names a client that isn't downloaded; false when the list can't be read. */
	private static boolean outdated(Path repository)
	{
		try
		{
			final URLConnection list = new URL("https://static.runelite.net/bootstrap.json").openConnection();
			list.setConnectTimeout(4000);
			list.setReadTimeout(4000);
			try (InputStream in = list.getInputStream())
			{
				final Matcher client = Pattern.compile("\"name\"\\s*:\\s*\"(client-\\d[^\"/]*\\.jar)\"")
					.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
				boolean found = false;
				boolean have = false;
				while (client.find())
				{
					found = true;
					have |= Files.exists(repository.resolve(client.group(1)));
				}
				return found && !have;
			}
		}
		catch (IOException e)
		{
			return false;
		}
	}
}

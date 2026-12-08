package com.pocketwave.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ChatFeedback {
	private ChatFeedback() {
	}

	public static void info(String message) {
		send(Component.literal("§a[PocketWave] §f" + message));
	}

	public static void error(String message) {
		send(Component.literal("§c[PocketWave] §f" + message));
	}

	static void send(Component component) {
		Minecraft client = Minecraft.getInstance();
		Runnable task = () -> {
			if (client.player != null) {
				client.player.sendSystemMessage(component);
			}
		};

		if (client.isSameThread()) {
			task.run();
		} else {
			client.execute(task);
		}
	}

	/**
	 * Turns long yt-dlp / bot-check stderr into a short player-facing line.
	 */
	static String friendlyError(String raw) {
		if (raw == null || raw.isBlank()) {
			return "Unknown error.";
		}

		String lower = raw.toLowerCase();

		if (lower.contains("sign in") || lower.contains("not a bot") || lower.contains("confirm you're not")
				|| lower.contains("confirm you are not")) {
			return "YouTube blocked this request. Update yt-dlp, or try another link.";
		}

		if (lower.contains("bundled tool missing") || lower.contains("rebuild the mod")) {
			return "Bundled yt-dlp is missing from the mod jar. Rebuild with network access.";
		}

		if (lower.contains("ffmpeg download declined") || lower.contains("allow it in /music settings")) {
			return "ffmpeg download was declined. Say yes when asked, enable it in /music settings, or install ffmpeg yourself.";
		}

		if (lower.contains("integrity check failed")) {
			return "A helper tool failed its safety check. Delete the pocketwave/bin folder and try again, or install yt-dlp/ffmpeg yourself.";
		}

		if (lower.contains("only http:// and https://")) {
			return "Only http:// and https:// links are supported.";
		}

		if (lower.contains("failed to download ffmpeg") || lower.contains("download exceeded")) {
			return "Could not download ffmpeg. Check your internet, or install ffmpeg on your PATH.";
		}

		if (lower.contains("yt-dlp") && (lower.contains("not found") || lower.contains("no such file")
				|| lower.contains("cannot find"))) {
			return "yt-dlp was not found (bundled extract failed). Install yt-dlp on your PATH.";
		}

		if (lower.contains("ffmpeg") && (lower.contains("not found") || lower.contains("no such file")
				|| lower.contains("cannot find"))) {
			return "ffmpeg was not found. Allow the download when prompted, enable it in /music settings, or install ffmpeg on your PATH.";
		}

		if (lower.contains("spotify")) {
			return "Spotify is not supported (requires login/DRM). Use YouTube, local files, or another supported link.";
		}

		if (lower.contains("requested format is not available") || lower.contains("only images are available")) {
			return "YouTube didn't offer a usable audio format for that video. Try another link.";
		}

		String firstLine = raw.lines()
				.map(String::trim)
				.filter(line -> !line.isEmpty())
				.findFirst()
				.orElse(raw.trim());

		if (firstLine.length() > 160) {
			return firstLine.substring(0, 157) + "...";
		}

		return firstLine;
	}
}

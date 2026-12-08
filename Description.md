# **What PocketWave is**

PocketWave is a Minecraft mod created to allow players to play music from YouTube, YouTube Music, and other supported sites*, anywhere, anytime!

Please read everything if possible.
## **Features:**

PocketWave has one simple feature: Allow the user to play music from YouTube or YouTube Music whenever they want. You can also make playlists, queue songs, and change a few settings.

### Commands:

> /music play <url/search term> | Find and play the audio track
> 
> /music local <path> | Play a local audio file (For offline playback)
> 
> /music pause | Pause (/music resume also works)
> 
> /music stop | Stops audio playback
>
> /music volup | Increases volume (/music voldown also works) — change the amount in /music settings
>
> /music volume <0-100> | Set volume
>
> /music now | Shows current track/status
>
> /music loop | Toggles looping of the current song
>
> /music queue <url/search term> | Queue a song to play next
>
> /music playlist | Opens the playlist GUI
>
> /music playlist <playlist name> | Play a saved playlist
>
> /music settings | Opens settings (default volume, volume step, HUD)

### Keybinds:
Unbound by default

- Pause/Resume
- Volume Up
- Volume Down
- Stop
- Toggle Loop
- Show Queue
- Open Playlists

### Playlists:

`/music playlist` opens a GUI where you can create playlists, add songs (search, URL, or whatever’s playing), reorder them with Move Up / Move Down, and loop the whole list. They save automatically. You can also start one with `/music playlist <name>`.

### Settings:

`/music settings` lets you set the default volume (next song starts at that level), how much volup/voldown changes, whether the now-playing HUD shows, and whether PocketWave may download ffmpeg. You can also drag the HUD preview to move it (or hit Reset HUD). There’s a **Setup guide** button that walks you through how PocketWave works (same guide that opens the first time you join a world).

### Setup Guide:

PocketWave's Setup Guide will walk you through how PocketWave works, the commands available, and explain everything in simple terms. All you need to get started playing music is here!

### HUD:

While a track is playing or paused (Or loading), a small widget shows the song title and a thin volume bar. It starts top-left, but you can drag it in `/music settings`. Hides with the rest of the HUD (F1).

### How it works:

1. PocketWave grabs the audio (yt-dlp is built in — no login needed)
2. It converts that into a temporary file, then plays it
3. Queued / playlist songs preload so the next one starts quicker
4. If ffmpeg isn’t already on your computer, PocketWave asks before downloading it once

## **Disclaimer:**

PocketWave was made and is maintained using artificial intelligence. As much as I like Minecraft modding, I have an extremely limited knowledge of coding, and therefore turned to AI to help make PocketWave a reality. However, all features are tested before publishing and the original ideas and features are mine.

## **Important links:**

> My Modrinth profile page: [Nyx-Modrinth](https://modrinth.com/user/nyxfall)
>
> My YouTube channel: [NyxFall](https://www.youtube.com/@nyxfallmc)
> 
> My Discord (For support and more): [NyxFall's Nighthold](https://discord.gg/2NnM5hWws2)
> 
> My PVP modpack: [Bare PVP](https://modrinth.com/modpack/bare-pvp)

## **Troubleshooting**
Explained by AI, since I don't understand

**“YouTube blocked this request…”**  
YouTube’s bot check rejected the download. Try again later, or use another link / a local file. This mod does not require Google login.

**ffmpeg download**  
If ffmpeg isn’t already installed, PocketWave asks before downloading it. It’s a small helper (~20–30 MB — not a big file) from GitHub into `pocketwave/bin`. You can also turn that on/off in `/music settings`, say yes/no in the setup guide, or install ffmpeg yourself (`brew install ffmpeg` on macOS).

**Spotify links**  
Not supported. Use YouTube, YouTube Music, SoundCloud, Bandcamp, direct audio URLs, or `/music local`.

*Sites supported by PocketWave are any sites that support yt-dlp, (https://github.com/yt-dlp/yt-dlp).

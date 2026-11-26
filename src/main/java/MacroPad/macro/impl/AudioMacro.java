package MacroPad.macro.impl;

import MacroPad.macro.Macro;
import javazoom.jl.player.Player;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class AudioMacro implements Macro {
    private final String filePath;
    private final boolean allowOverlap;
    
    // MP3 players
    private final List<Player> activePlayers = new ArrayList<>();
    private Player currentPlayer;

    // WAV clips
    private final List<Clip> activeClips = new ArrayList<>();
    private Clip currentClip;

    // Pre-loaded WAV bytes for efficiency
    private byte[] wavAudioBytes;
    private AudioFormat wavAudioFormat;
    private boolean isWav = false;

    private final Object lock = new Object();

    public AudioMacro(String filePath, boolean allowOverlap) {
        this.filePath = filePath;
        this.allowOverlap = allowOverlap;
        this.isWav = filePath.toLowerCase().endsWith(".wav");

        if (isWav) {
            loadWavData();
        }
    }

    private void loadWavData() {
        try {
            InputStream inputStream;
            File file = new File(filePath);

            if (file.isAbsolute() && file.exists()) {
                inputStream = new FileInputStream(file);
            } else {
                inputStream = getClass().getResourceAsStream("/sounds/" + filePath);
            }

            if (inputStream != null) {
                try (InputStream bufferedStream = new BufferedInputStream(inputStream);
                     AudioInputStream audioStream = AudioSystem.getAudioInputStream(bufferedStream)) {
                    wavAudioFormat = audioStream.getFormat();
                    wavAudioBytes = audioStream.readAllBytes();
                }
            } else {
                System.out.println("WAV File not found: " + filePath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void execute() {
        synchronized (lock) {
            if (!allowOverlap) {
                stopCurrentPlayback();
            }

            if (isWav) {
                playWav();
            } else {
                playMp3();
            }
        }
    }

    private void playWav() {
        if (wavAudioBytes == null || wavAudioFormat == null) {
            loadWavData();
            if (wavAudioBytes == null) return;
        }

        try {
            AudioInputStream stream = new AudioInputStream(
                    new ByteArrayInputStream(wavAudioBytes),
                    wavAudioFormat,
                    wavAudioBytes.length / wavAudioFormat.getFrameSize()
            );

            Clip clip = AudioSystem.getClip();
            clip.open(stream);

            if (allowOverlap) {
                activeClips.add(clip);
            } else {
                currentClip = clip;
            }

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    synchronized (lock) {
                        activeClips.remove(clip);
                        if (currentClip == clip) {
                            currentClip = null;
                        }
                    }
                }
            });

            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playMp3() {
        try {
            InputStream inputStream;
            File file = new File(filePath);

            if (file.isAbsolute() && file.exists()) {
                inputStream = new FileInputStream(file);
            } else {
                inputStream = getClass().getResourceAsStream("/sounds/" + filePath);
            }

            if (inputStream == null) {
                System.out.println("MP3 File not found: " + filePath);
                return;
            }

            Player player = new Player(inputStream);
            if (allowOverlap) {
                activePlayers.add(player);
            } else {
                currentPlayer = player;
            }

            Thread playbackThread = new Thread(() -> {
                try {
                    player.play();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    player.close();
                    synchronized (lock) {
                        activePlayers.remove(player);
                        if (currentPlayer == player) {
                            currentPlayer = null;
                        }
                    }
                }
            });

            playbackThread.setName("AudioMacro-Playback");
            playbackThread.setDaemon(true);
            playbackThread.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        synchronized (lock) {
            stopCurrentPlayback();
        }
    }

    private void stopCurrentPlayback() {
        if (currentPlayer != null) {
            currentPlayer.close();
            currentPlayer = null;
        }
        for (Player player : new ArrayList<>(activePlayers)) {
            player.close();
        }
        activePlayers.clear();

        if (currentClip != null) {
            currentClip.stop();
            currentClip.close();
            currentClip = null;
        }
        for (Clip clip : new ArrayList<>(activeClips)) {
            clip.stop();
            clip.close();
        }
        activeClips.clear();
    }

    public String getFilePath() {
        return filePath;
    }

    public boolean isAllowOverlap() {
        return allowOverlap;
    }
}

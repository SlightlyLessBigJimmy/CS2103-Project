package frontend;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

public class SoundTest {
    private static final String FILE = "sounds/WetSquish.wav";   // any short WAV in the project works
    private static final float RATE = 44100f;
    private static final int MAX = 10_000_000;
    private static int len;   // how many samples the file takes to finish

    @BeforeAll
    static void measureFile() {
        assumeTrue(new File(FILE).exists(), FILE + " not found (run tests from the project root)");
        len = run(new Sound(FILE, false), RATE);
        assertTrue(len > 100 && len < MAX, "unexpected file length: " + len);
    }

    /** Pulls samples until the sound stops (or MAX is hit) and returns how many it took. */
    private static int run(Sound s, float rate) {
        int n = 0;
        while (s.isPlaying() && n < MAX) {
            s.nextSample(rate);
            n++;
        }
        return n;
    }
    @Test
    void loadsValidFile() {
        assertTrue(new Sound(FILE, false).isLoaded());
    }

    @Test
    void missingFileIsNotLoaded() {
        assertFalse(new Sound("does/not/exist.wav", false).isLoaded());
    }

    @Test
    void nameIsTheFilePath() {
        assertEquals(FILE, new Sound(FILE, false).name);
    }

    @Test
    void newSoundIsPlayingImmediately() {
        assertTrue(new Sound(FILE, false).isPlaying());
    }

    @Test
    void stoppedSoundOutputsSilence() {
        Sound s = new Sound(FILE, true);
        s.stop();
        assertFalse(s.isPlaying());
        assertEquals(0.0, s.nextSample(RATE));
    }

    @Test
    void playOnUnloadedSoundDoesNothing() {
        Sound missing = new Sound("does/not/exist.wav", false);
        missing.stop();
        missing.play();
        assertFalse(missing.isPlaying());
    }

    @Test
    void doublePitchFinishesInHalfTheSamples() {
        Sound s = new Sound(FILE, false);
        s.setImmediatePitch(2f);
        s.setTargetPitch(2f);
        assertEquals(len / 2.0, run(s, RATE), 2);
    }

    @Test
    void zeroVolumeIsSilent() {
        Sound s = new Sound(FILE, true);
        s.setImmediateVolume(0f);
        s.setTargetVolume(0f);
        for (int i = 0; i < 1000; i++) assertEquals(0.0, s.nextSample(RATE), 1e-9);
    }

    @Test
    void trimmedSoundIsShorterThanUntrimmed() {
        Sound trimmed = new Sound(FILE, false, 0.001);
        assertTrue(run(trimmed, RATE) < len);
    }

    @Test
    void absurdTrimIsIgnored() {
        Sound s = new Sound(FILE, false, 1000);
        assertTrue(s.isLoaded());
        assertEquals(len, run(s, RATE), 1);
    }

    @Test
    void copyOfLoadedSoundIsLoaded() {
        assertTrue(new Sound(new Sound(FILE, false)).isLoaded());
    }

    @Test
    void copyOfUnloadedSoundIsNotLoaded() {
        assertFalse(new Sound(new Sound("does/not/exist.wav", false)).isLoaded());
    }

}

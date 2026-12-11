package frontend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SoundManagerTest {

    @Test
    void clampAboveSpeed(){
        assertEquals(SoundManager.pitchForSpeed(100), SoundManager.pitchForSpeed(500));
        assertEquals(SoundManager.volumeForSpeed(100), SoundManager.volumeForSpeed(500));
    }

    @Test
    void clampBelowSpeed(){
        assertEquals(SoundManager.pitchForSpeed(0), SoundManager.pitchForSpeed(-200));
        assertEquals(SoundManager.volumeForSpeed(0), SoundManager.volumeForSpeed(-100));
    }

    @Test
    void pitchIsOneAtStandstillAndTwoAtTopSpeed() {
        assertEquals(1.0f, SoundManager.pitchForSpeed(0) );
        assertEquals(2.0f, SoundManager.pitchForSpeed(100) );
    }

    @Test
    void volumeIsZeroAtStandstill() {
        assertEquals(0f, SoundManager.volumeForSpeed(0));
    }

    @Test
    void volumeAtTopSpeedMatchesFormula() {
        assertEquals((float) (Math.E / 4), SoundManager.volumeForSpeed(100), 1e-5f);
    }





}
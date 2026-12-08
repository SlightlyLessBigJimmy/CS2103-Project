package frontend;

import backend.Player;
import backend.Vector3;

import javax.sound.sampled.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

//Plays every sound in the game.
//Instead of opening a Clip per sound we open ONE line to the sound card and mix every playing Sound into it ourselves.
//That lets us change the engine pitch/volume smoothly every sample and lets many sounds play at once.
//
//How to use it from anywhere (i.e the backend):
//    Main.soundManager.play(SoundManager.SoundEffect.CRASH);                       //full volume, i.e the player exploding
//    Main.soundManager.playAt(SoundManager.SoundEffect.SQUISH, bush.transform.position); //quieter the further it is from the player
//
//update() must be called once per frame while the game is playing (Main does this)
public class SoundManager implements InputListener {

    //All the one shot sounds the game can play
    public enum SoundEffect {
        CRASH,  //BoomSound - a car crashed and exploded
        SQUISH, //WetSquish - ran over an animal / something that doesnt make you crash
        HONK    //VehicleHonk - a car horn
    }

    //---------------------------------------- files ----------------------------------------
    //javax.sound can NOT read mp3 so these must be .wav files
    private static final String CRASH_FILE  = "sounds/BoomSound.wav";
    private static final String SQUISH_FILE = "sounds/WetSquish.wav";
    private static final String HONK_FILE   = "sounds/VehicleHonk.wav";
    //The engine tries these in order and uses the first one that loads
    private static final String[] ENGINE_FILES = {"sounds/VehicleDriveSound.wav", "sounds/engine.wav"};
    private static final double ENGINE_TRIM = 0.05; //seconds cut off each end of the engine loop so there is no gap when it loops

    //---------------------------------------- sound card ----------------------------------------
    private static final float OUTPUT_RATE = 44100f;           // samples per second sent to the sound card
    private static final int BYTES_PER_SAMPLE = 2;            // 16-bit audio = 2 bytes per sample
    private static final int BUFFER_SIZE_BYTES = 8192;        // ~93 ms at 44.1 kHz mono. More margin for hitches; drop to 4096 for less delay.

    //---------------------------------------- engine feel ----------------------------------------
    private static final float IDLE_VOLUME = 0.35f;
    private static final float REVVING_VOLUME = 0.7f;
    private static final float IDLE_PITCH = 0.8f;
    private static final float REVVING_PITCH = 1.3f;
    private static final float VOLUME_RISE_RATE = 6f;  //per second, how fast the engine gets louder when you hit the gas
    private static final float VOLUME_FALL_RATE = 3f;  //how fast it quiets down when you let go
    private static final float PITCH_RISE_RATE = 1.5f; //revs climb a bit slower than volume so it sounds like the engine spinning up
    private static final float PITCH_FALL_RATE = 1.0f;

    //---------------------------------------- effect feel ----------------------------------------
    private static final float CRASH_VOLUME = 1.0f;
    private static final float SQUISH_VOLUME = 0.9f;
    private static final float HONK_VOLUME = 0.8f;
    private static final float HONK_FADE_RATE = 25f;   //per second, how quickly the horn cuts out when you let go of the key
    private static final double HEARING_DISTANCE = 80; //game units, past this distance playAt() sounds are silent
    private static final int MAX_EFFECT_VOICES = 16;   //stops 100 squishes in one frame from blowing out your ears

    private final Player PLAYER;

    private SourceDataLine soundCardLine;// the line we will be running the data through
    private byte[] outputBytes;            // reusable scratch buffer, sized to the line buffer
    private int[] mixBuffer;               // every sound gets added together in here before being sent

    private Sound engine;                                                  // the looping engine sound
    private final Map<SoundEffect, Sound> effectTemplates = new EnumMap<>(SoundEffect.class); //loaded once, copied to play
    private final List<Sound> activeEffects = new ArrayList<>();           // one shot sounds currently playing
    private final Queue<Sound> pendingEffects = new ConcurrentLinkedQueue<>(); //sounds asked to play since the last update
    private Sound playerHorn;                                              // so we can fade the horn when the key is released

    private float masterVolume = 1f; // 0 to 1, for a settings slider later

    public SoundManager(Player player) {
        //This function will start the engine audio loop and load every sound effect
        this.PLAYER = player;
        loadSounds();
        this.start();
    }

    private void loadSounds(){
        for (String file : ENGINE_FILES) {
            Sound candidate = new Sound(file, true, ENGINE_TRIM);
            if (candidate.isLoaded()) {
                engine = candidate;
                break;
            }
        }
        if (engine != null) {
            engine.setSmoothing(VOLUME_RISE_RATE, VOLUME_FALL_RATE, PITCH_RISE_RATE, PITCH_FALL_RATE);
            engine.setVolumeNow(IDLE_VOLUME);
            engine.setPitchNow(IDLE_PITCH);
            engine.play();
        } else {
            System.err.println("SoundManager: no engine sound could be loaded");
        }

        loadEffect(SoundEffect.CRASH, CRASH_FILE);
        loadEffect(SoundEffect.SQUISH, SQUISH_FILE);
        loadEffect(SoundEffect.HONK, HONK_FILE);
    }

    private void loadEffect(SoundEffect effect, String file){
        Sound sound = new Sound(file, false);
        if (sound.isLoaded()) {
            effectTemplates.put(effect, sound);
        } else {
            System.err.println("SoundManager: " + effect + " is disabled (could not load " + file + ")");
        }
    }

    private void start(){
        try {
            //Now that we have mono 16 bit short arrays we can open up the line to play audio through
            AudioFormat out = new AudioFormat(OUTPUT_RATE,16,1,true,false);
            soundCardLine = AudioSystem.getSourceDataLine(out);
            soundCardLine.open(out, BUFFER_SIZE_BYTES);
            soundCardLine.start();
            outputBytes = new byte[soundCardLine.getBufferSize()];
            mixBuffer = new int[outputBytes.length / BYTES_PER_SAMPLE];
        } catch (Exception e) {
            System.err.println("Sound Disabled: "  + e.getMessage());
            soundCardLine = null;
        }
    }

    //---------------------------------------- public controls ----------------------------------------

    //plays a sound effect at its normal volume
    public void play(SoundEffect effect){
        play(effect, 1f);
    }

    //plays a sound effect, volume is 0 to 1 and multiplies the effects normal volume
    //returns the voice so the caller can stop/fade it early (or null if it couldnt play)
    public Sound play(SoundEffect effect, float volume){
        Sound template = effectTemplates.get(effect);
        if (template == null || volume <= 0) return null;

        Sound voice = new Sound(template);
        voice.setVolumeNow(baseVolume(effect) * volume);
        voice.play();
        pendingEffects.add(voice);//picked up next update() so this is safe to call from any thread
        return voice;
    }

    //plays a sound effect that happened somewhere in the world, the further from the player the quieter
    //i.e another car honking or a bush being run over by an NPC
    public void playAt(SoundEffect effect, Vector3 worldPosition){
        if (PLAYER == null || worldPosition == null) {
            play(effect);
            return;
        }
        double distance = PLAYER.transform.position.distance(worldPosition);
        float volume = (float) (1 - distance / HEARING_DISTANCE);
        if (volume <= 0) return;//too far away to hear
        play(effect, volume * volume);//squaring makes it fall off more naturally than a straight line
    }

    //starts the players horn, it keeps going until stopHorn() or the clip ends
    public void startHorn(){
        if (playerHorn != null && playerHorn.isPlaying()) return;//already honking
        playerHorn = play(SoundEffect.HONK, 1f);
        if (playerHorn != null) {
            playerHorn.setSmoothing(50f, HONK_FADE_RATE, 50f, 50f);
        }
    }

    //fades the players horn out quickly
    public void stopHorn(){
        if (playerHorn != null) {
            playerHorn.fadeOut();
            playerHorn = null;
        }
    }

    //stops every sound effect (but not the engine), useful when going back to the main menu
    public void stopAllEffects(){
        pendingEffects.clear();
        for (Sound sound : activeEffects) sound.stop();
        activeEffects.clear();
        playerHorn = null;
    }

    public void setMasterVolume(float volume){
        masterVolume = Math.clamp(volume, 0f, 1f);
    }

    public float getMasterVolume(){
        return masterVolume;
    }

    //the player pressed or released a key
    @Override
    public void onAction(String action, boolean pressed){
        if (action.equals("honk")) {
            if (pressed) startHorn();
            else stopHorn();
        }
    }

    //---------------------------------------- every frame ----------------------------------------

    //updates audio to match what is happening in game i.e accelerating or braking
    public void update(){
        if(soundCardLine == null) return;

        updateSoundTargets();
        collectPendingEffects();
        fillSoundCardBuffer();
    }

    private void updateSoundTargets(){
        if (engine == null || PLAYER == null) return;
        boolean accelerating = Boolean.TRUE.equals(PLAYER.isAccelerating());
        engine.setTargetVolume(accelerating ? REVVING_VOLUME : IDLE_VOLUME);
        engine.setTargetPitch(accelerating ? REVVING_PITCH : IDLE_PITCH);
    }

    private void collectPendingEffects(){
        Sound sound = pendingEffects.poll();
        while (sound != null) {
            if (activeEffects.size() >= MAX_EFFECT_VOICES) {
                activeEffects.removeFirst().stop();//drop the oldest sound to make room
            }
            activeEffects.add(sound);
            sound = pendingEffects.poll();
        }
    }

    //this fills the sound card buffer with the audio we want to play.
    private void fillSoundCardBuffer(){
        int bytesFree = soundCardLine.available();// how much left can we write to the buffer
        bytesFree = Math.min(bytesFree, outputBytes.length);
        bytesFree -= bytesFree % BYTES_PER_SAMPLE; //We only want to write full samples since a sample is 2 bytes we dont want only half a sample

        if(bytesFree <= 0) return;//The buffer is too full lets wait till next frame

        int sampleCount = bytesFree / BYTES_PER_SAMPLE;
        java.util.Arrays.fill(mixBuffer, 0, sampleCount, 0);//start from silence

        //add every playing sound on top of each other
        if (engine != null) engine.mixInto(mixBuffer, sampleCount, OUTPUT_RATE);
        Iterator<Sound> it = activeEffects.iterator();
        while (it.hasNext()) {
            Sound sound = it.next();
            sound.mixInto(mixBuffer, sampleCount, OUTPUT_RATE);
            if (!sound.isPlaying()) it.remove();//finished sounds get thrown away
        }

        for (int i = 0; i < sampleCount; i++) {
            //apply master volume then clamp so loud sounds stacked together clip instead of wrapping around into static
            int mixed = Math.clamp((long) (mixBuffer[i] * masterVolume), Short.MIN_VALUE, Short.MAX_VALUE);
            int byteIndex = i * BYTES_PER_SAMPLE;
            outputBytes[byteIndex] = (byte) mixed;//spilts the sample into 2 bytes since one sample is two bites
            outputBytes[byteIndex + 1] = (byte) (mixed >> 8);//only want the latter half of the 2 bytes so if the bit >8 take those
        }

        //We write to the buffer sound card line with the bytes we want the offset and the length
        soundCardLine.write(outputBytes, 0, bytesFree);
    }

    private float baseVolume(SoundEffect effect){
        return switch (effect) {
            case CRASH -> CRASH_VOLUME;
            case SQUISH -> SQUISH_VOLUME;
            case HONK -> HONK_VOLUME;
        };
    }
}

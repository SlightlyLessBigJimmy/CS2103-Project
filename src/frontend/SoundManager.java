package frontend;

import Main.Main;
import backend.ComponentReference;
import backend.Player;
import backend.RigidBody;

import javax.sound.sampled.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * This class acts as the sound engine for all sound in the game. Every thing that wants to be played goes through here
 */
public class SoundManager implements InputListener {

    private final Player PLAYER;

    private static final int BYTES_PER_SAMPLE = 2;            // 16-bit audio = 2 bytes per sample
    private static final int BUFFER_SIZE_BYTES = 8192;        // ~93 ms at 44.1 kHz mono. More margin for hitches; drop to 4096 for less delay.


    private static final float sampleRate = 44100f;
    private SourceDataLine soundCardLine;// the line we will be running the data through
    private byte[] outputBytes;            // reusable scratch buffer, sized to the line buffer

    private float masterVolume;

    private ArrayList<Sound> sounds;

    //All the one shot sounds the game can play
    public enum SoundEffect {
        CRASH,  //BoomSound - a car crashed and exploded
        SQUISH, //WetSquish - ran over an animal / something that doesnt make you crash
        HONK    //VehicleHonk - a car horn
    }

    //javax.sound can NOT read mp3 so these must be .wav files
    private static final String CRASH_FILE = "sounds/BoomSound.wav";
    private static final String SQUISH_FILE = "sounds/WetSquish.wav";
    private static final String HONK_FILE = "sounds/VehicleHonk.wav";
    //The engine tries these in order and uses the first one that loads
    private static final String[] ENGINE_FILES = {"sounds/VehicleDriveSound.wav", "sounds/engine.wav"};
    private static final double ENGINE_TRIM = 0.05; //seconds cut off each end of the engine loop so there is no gap when it loops

    private static final float CRASH_VOLUME = 1.0f;
    private static final float SQUISH_VOLUME = 0.9f;
    private static final float HONK_VOLUME = 0.8f;
    private static final float HONK_FADE_RATE = 25f;   //per second, how quickly the horn cuts out when you let go of the key
    private static final double HEARING_DISTANCE = 80; //game units, past this distance playAt() sounds are silent
    private static final int MAX_EFFECT_VOICES = 16;   //stops 100 squishes in one frame from blowing out your ears

    private Sound engine;                                                  // the looping engine sound
    private final Map<SoundEffect, Sound> effectTemplates = new EnumMap<>(SoundEffect.class); //loaded once, copied to play
    private final List<Sound> activeEffects = new ArrayList<>();           // one shot sounds currently playing
    private final GenericQueue<Sound> pendingEffects = new GenericQueue<>(); //sounds asked to play since the last update
    private Sound playerHorn;

    /**Constructor for soundManager | instantiated once per game instance
     * @param player The player to get certain data like speed from
     */
    public SoundManager(Player player) {
        //This function will start the engine audio loop and the brake audio loop
        this.PLAYER = player;
        this.sounds = new ArrayList<Sound>();
        if(Main.renderer.getSettingsScreen() != null){
            this.masterVolume = Main.renderer.getSettingsScreen().getMasterVolumeFromSlider();
        }else{
            this.masterVolume = 0.5f;
        }
        loadSounds();
        this.start();

    }





    /** Adds a sound to the soundsList to then be played
     * @param sound the sound fully instantiated we want to play
     */
    public void addSound(Sound sound) {
        sounds.add(sound);
    }

    /** Loads the sounds at init to then play later
     *  Loaded once and cached to lower load times
     */
    private void loadSounds() {
        Sound bgMusic = new Sound("sounds/JerseySlideMusic.wav", true);
        for (String file : ENGINE_FILES) {
            Sound candidate = new Sound(file, true, ENGINE_TRIM);
            if (candidate.isLoaded()) {
                engine = candidate;
                break;
            }

        }
        if (engine != null) {
            addSound(engine);
            engine.play();
        } else {
            System.err.println("SoundManager: no engine sound could be loaded");
        }
        addSound(bgMusic);
        bgMusic.play();

        loadEffect(SoundEffect.CRASH, CRASH_FILE);
        loadEffect(SoundEffect.SQUISH, SQUISH_FILE);
        loadEffect(SoundEffect.HONK, HONK_FILE);
    }

    /**
     * Binds and loads a sound to an enum
     * @param effect the enum effect from [SoundEffect] to be player
     * @param file the file path of the sound wanted to bind to that enum
     */
    private void loadEffect(SoundEffect effect, String file) {
        Sound sound = new Sound(file, false);
        if (sound.isLoaded()) {
            effectTemplates.put(effect, sound);
        } else {
            System.err.println("SoundManager: " + effect + " is disabled (could not load " + file + ")");
        }
    }

    /**
     * Starts playing sound through custom bytebuffering pipeline
     * Opens sound card and manipulates the bytes of a .wav file to then stream into that soundcardline
     */
    private void start() {
        try {
            //Now that we have a mono 16 bit short array we can open up the line to play audio through
            AudioFormat out = new AudioFormat(sampleRate, 16, 1, true, false);
            soundCardLine = AudioSystem.getSourceDataLine(out);
            soundCardLine.open(out, BUFFER_SIZE_BYTES);
            soundCardLine.start();
            outputBytes = new byte[soundCardLine.getBufferSize()];

        } catch (Exception e) {
            System.err.println("Sound Disabled: " + e.getMessage());
            soundCardLine = null;
        }
    }

    /**
     *  Plays a preloaded soundeffect at a default volume of 1
     * @param effect the effect/sound wanted to be played
     */
    public void play(SoundEffect effect) {
        play(effect, 1f);
    }


    /**
     * plays a sound effect, volume is 0 to 1 and multiplies the effects normal volume
     * @param effect the sound effect wanted to be played
     * @param volume the volume of the sound to be played; 0.0 -> 1.0
     * @return the voice so the caller can stop/fade it early (or null if it couldnt play)
     */
    public Sound play(SoundEffect effect, float volume) {
        Sound template = effectTemplates.get(effect);
        if (template == null || volume <= 0) return null;

        Sound voice = new Sound(template);
        voice.setImmediateVolume(baseVolume(effect) * volume);
        voice.play();
        pendingEffects.add(voice);//picked up next update() so this is safe to call from any thread
        return voice;
    }

    /**Overloaded method for playing a sound with altered pitch and volume
     * @param effect the sound effect wanting to be played
     * @param volume the volume of the sound; 0.0 -> 1.0
     * @param pitch the pitch of the sound; 1.0 default
     * @return the voice so the caller can stop/fade it early (or null if it couldnt play)
     */
    public Sound play(SoundEffect effect, float volume, float pitch) {
        Sound template = effectTemplates.get(effect);
        if (template == null || volume <= 0) return null;

        Sound voice = new Sound(template);
        voice.setImmediateVolume(baseVolume(effect) * volume);
        voice.setImmediatePitch(pitch);
        voice.play();
        pendingEffects.add(voice);//picked up next update() so this is safe to call from any thread
        return voice;
    }


    /** starts the players horn
     *  keeps playing until StopHorn or the audio clip ends
     */
    public void startHorn() {
        if (playerHorn != null && playerHorn.isPlaying()) return;//already honking
        playerHorn = play(SoundEffect.HONK, 1f);
        if (playerHorn != null) {
            // playerHorn.setSmoothing(50f, HONK_FADE_RATE, 50f, 50f);
        }
    }

    /**
     * Stops the players horn from playing with a quick fadeout
     */
    public void stopHorn() {
        if (playerHorn != null) {
            playerHorn.fadeOut();
            playerHorn = null;
        }
    }

    //stops every sound effect (but not the engine), useful when going back to the main menu

    /**
     * stops any more effects from playing and stops every active effect
     */
    public void stopAllSounds() {
        pendingEffects.clear();
        for (Sound sound : activeEffects) sound.stop();
        activeEffects.clear();
        sounds = new ArrayList<>();
        playerHorn = null;
    }

    /**
     * Sets the master volume of every sound
     * @param volume the new volume to use clamped from 0.0 to 1.0
     */
    public void setMasterVolume(float volume) {
        masterVolume = Math.clamp(volume, 0f, 1f);
    }

    /**
     *  Returns the master volume
     * @return the master volume as a float
     */
    public float getMasterVolume() {
        return masterVolume;
    }

    //the player pressed or released a key
    /** Detects an action either pressed or released a key
     * param action the action that happened
     * param pressed a boolean; true if just pressed false if just released
     */
    @Override
    public void onAction(String action, boolean pressed) {
        if (action.equals("h")) {
            if (pressed) startHorn();
            else stopHorn();
        }
    }

    /**
     * Collects all pending effects and adds them to the activeEffects
     */
    private void collectPendingEffects() {
        Sound sound = pendingEffects.poll();
        while (sound != null) {
            if (activeEffects.size() >= MAX_EFFECT_VOICES) {
                activeEffects.removeFirst().stop();//drop the oldest sound to make room
            }
            activeEffects.add(sound);
            sound = pendingEffects.poll();
        }
    }


    //updates audio to match what is happening in game i.e accelerating or braking

    /**
     * Updates the sound targets for the engine
     * Called every frame
     * refills the soundcard buffer
     */
    public void update() {
        if (soundCardLine == null) return;
        engineSoundVolumeChange(PLAYER);
        engineSoundPitchChange(PLAYER);
        collectPendingEffects();
        fillSoundCardBuffer();
    }

    //this fills the sound card buffer with the audio we want to play.

    /**
     * This fills the sound card with the bytes of every active effect and sound
     * It takes their amplitudes and adds them up every sample/2 bytes
     * It then writes that to the sound cards bufffer line
     */
    private void fillSoundCardBuffer() {

        int bytesFree = soundCardLine.available();// how much left can we write to the buffer

        bytesFree -= bytesFree % BYTES_PER_SAMPLE; //We only want to write full samples since a sample is 2 bytes we dont want only half a sample

        if (bytesFree <= 0) return;//The buffer is too full lets wait till next frame

        for (int byteIndex = 0; byteIndex < bytesFree; byteIndex += BYTES_PER_SAMPLE) { //for every sample
            double mixedAmplitudes = 0;
            for (int i = 0; i < activeEffects.size(); i++) {//add the active effects
                mixedAmplitudes +=  (activeEffects.get(i).nextSample(sampleRate) * masterVolume);
            }

            Iterator<Sound> soundIterator = sounds.iterator();

            while(soundIterator.hasNext()){
                Sound sound = soundIterator.next();
                if (sound.isPlaying()){//add the sounds if playing
                    mixedAmplitudes += (sound.nextSample(sampleRate) * masterVolume);
                }else{
                    soundIterator.remove();
                }
            }


          //  mixedAmplitudes *= masterVolume;//sets master volume
            short outputSample = (short) (Math.clamp(mixedAmplitudes, -32768, 32767)); //sets master volume since i.e 50% halves the waves amplitude
            //clamps it so we dont ever overflow that will make the sound super off

            outputBytes[byteIndex] = (byte) outputSample;//spilts the sample into 2 bytes since one sample is two bites
            outputBytes[byteIndex + 1] = (byte) (outputSample >> 8);//only want the latter half of the 2 bytes so if the bit >8 take those

        }

        //We write to the buffer sound card line with the bytes we want the offset and the length
        soundCardLine.write(outputBytes, 0, bytesFree);
    }

    //helper for engineSOundPitchChange
    public static float pitchForSpeed(double speed){
        double maxSpeed = 100;//pre-calculated
        double speedRatio = Math.min(speed / maxSpeed, 1.0);

        double inGear = 0;
        float startingPitch = 0;

        if (speedRatio <= 0.25) {//how far in gear are we?
            inGear = (speedRatio) / 0.25;
            startingPitch = 1.0f;
        } else if (speedRatio <= 0.5) {
            inGear = (speedRatio - 0.25) / 0.25;
            startingPitch = 1.20f;
        } else if (speedRatio <= 0.75) {
            inGear = (speedRatio - 0.5) / 0.25;
            startingPitch = 1.35f;
        } else {
            inGear = (speedRatio - 0.75) / 0.25;
            startingPitch = 1.50f;
        }

        return Math.max(1.0f, (float) (startingPitch + (2.0f - startingPitch) * inGear));
    }

    public static float volumeForSpeed(double speed){
        double maxSpeed = 100;//pre-calculated
        double speedRatio = Math.min(speed / maxSpeed, 1.0);

        float volume = 0;

        //I created these functions for the speed curve in desmos

        if (speedRatio > 0) {
            if (speedRatio <= 0.25) {
                volume = (float) (((double) 1 / 12) * Math.exp(4 * speedRatio));
            } else if (speedRatio <= 0.5) {
                volume = (float) (((double) 1 / 12) * Math.exp(3 * speedRatio));
            } else if (speedRatio <= 0.75) {
                volume = (float) (((double) 1 / 8) * Math.exp(2 * speedRatio));
            } else {
                volume = (float) (((double) 1 / 4) * Math.exp(speedRatio));
            }
        }
        return Math.max(0.0f, volume);
    }

    /**
     * This changes the engines sounds pitch to match what the players speed is
     * This is using math and equations from desmos for realistic sounding audio
     * @param player the player to get speed from
     */
    public void engineSoundPitchChange(Player player) {
        if (engine == null) return;

        double speed = ((RigidBody) player.getComponent(ComponentReference.RIGIDBODY)).getSpeed();
        float pitch = pitchForSpeed(speed);

        engine.setTargetPitch(pitch);
    }

    /**
     * This changes the engines sounds volume to match what the players speed is
     * This is using math and equations from desmos for realistic sounding audio
     * @param player the player to get speed from
     */
    public void engineSoundVolumeChange(Player player) {
        if (engine == null) return;

        double speed = ((RigidBody) player.getComponent(ComponentReference.RIGIDBODY)).getSpeed();
        float volume = volumeForSpeed(speed);
        engine.setTargetVolume(volume);
    }

    /**
     * Gets the base volume for each sound effect
     * @param effect the sound effect to get its base volume
     * @return the volume of the sound effect from 0.0 - 1.0
     */
    private float baseVolume(SoundEffect effect) {
        return switch (effect) {
            case CRASH -> CRASH_VOLUME;
            case SQUISH -> SQUISH_VOLUME;
            case HONK -> HONK_VOLUME;
        };
    }
}





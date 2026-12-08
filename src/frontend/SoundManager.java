package frontend;

import backend.Player;
import backend.Vector3;

import javax.sound.sampled.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Objects;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;


public class SoundManager implements InputListener  {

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
    private static final String CRASH_FILE  = "sounds/BoomSound.wav";
    private static final String SQUISH_FILE = "sounds/WetSquish.wav";
    private static final String HONK_FILE   = "sounds/VehicleHonk.wav";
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
    private final Queue<Sound> pendingEffects = new ConcurrentLinkedQueue<>(); //sounds asked to play since the last update
    private Sound playerHorn;
    public SoundManager(Player player) {
        //This function will start the engine audio loop and the brake audio loop
        this.PLAYER = player;
        this.start();
        this.sounds = new ArrayList<Sound>();
        this.masterVolume = 0.5f;
        loadSounds();
    }

    public void addSound(Sound sound){
        sounds.add(sound);
    }

    private void checkSounds(){
        sounds.removeIf(sound -> !sound.isPlaying());//remove sound if it is not playing
    }

    /**
     *
     * @param name the filename of the sound
     * @return the sound or null if not there
     */
    public Sound getSound(String name){
        name = name+".wav";
        for(Sound sound: sounds){
            if(Objects.equals(sound.name, name)){
                return sound;
            }
        }
        return null;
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
            //Now that we have a mono 16 bit short array we can open up the line to play audio through
            AudioFormat out = new AudioFormat(sampleRate,16,1,true,false);
            soundCardLine = AudioSystem.getSourceDataLine(out);
            soundCardLine.open(out, BUFFER_SIZE_BYTES);
            soundCardLine.start();
            outputBytes = new byte[soundCardLine.getBufferSize()];

            //Old way of doing things backup if things fail
//            engine.open(engineSoundFile);//opens the audio to play on the clop
//
//            float rate = engine.getFormat().getFrameRate();
//            int trim = (int) (rate * 0.05); // cut the first and end of the clip to avoid gaps in audio
//            int start = trim;
//            int end = engine.getFrameLength() -1 - trim;
//
//            gain = (FloatControl) engine.getControl(FloatControl.Type.MASTER_GAIN);
//            gain.setValue(20f * (float) Math.log10(engineVolIdle));//25% volume to start should be controlled by players settings though
//
//            engine.setLoopPoints(start,end);
//            engine.setFramePosition(start);
//            engine.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            System.err.println("Sound Disabled: "  + e.getMessage());
            soundCardLine = null;
        }
    }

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


    //updates audio to match what is happening in game i.e accelerating or braking
    public void update(){
        if(soundCardLine == null) return;

        //updateSoundTargets();
       // long t0 = System.nanoTime();
        engineSoundVolumeChange(PLAYER);
        engineSoundPitchChange(PLAYER);
        collectPendingEffects();
        fillSoundCardBuffer();
        //long t1 = System.nanoTime();

        //System.out.println("Time to fill sound card buffer: " + (t1-t0)/1000);

        //checkSounds();

        //old way of doing things
//        float throttleTarget = PLAYER.isAccelerating()? 1f : 0f;
//        float throttleSpeedMag = throttleTarget > throttle ? 6f: 3f;
//
//        throttle += (throttleTarget-throttle) * (1f - (float) Math.exp(-throttleSpeedMag * Timing.deltaTime()));
//        float targetVolume = (float)(engineVolIdle + throttle) * 0.75f;
//
//        float volSpeedMag = targetVolume > engineVol ? 8: 4f;
//       // engineVol += ( targetVolume - engineVol) * (1f - (float) Math.exp(-volSpeedMag * Timing.deltaTime()));
//        engineVol = targetVolume;
//        gain.setValue(20f * (float) Math.log10(engineVol));
//        //float db = engineVol <= 0.0001f ? gain.getMinimum() : 15f * (float) Math.log10(engineVol);
//       // gain.setValue(Math.clamp(db, gain.getMinimum(),gain.getMaximum()));
    }

//    private void updateSoundTargets(){
//        targetVolume = PLAYER.isAccelerating() ? REVVING_VOLUME : IDLE_VOLUME;
//        targetPitch  = PLAYER.isAccelerating() ? REVVING_PITCH  : IDLE_PITCH;
//    }

    //this fills the sound card buffer with the audio we want to play.
    private void fillSoundCardBuffer(){

        int bytesFree = soundCardLine.available();// how much left can we write to the buffer

        bytesFree -= bytesFree % BYTES_PER_SAMPLE; //We only want to write full samples since a sample is 2 bytes we dont want only half a sample

        if(bytesFree <= 0) return;//The buffer is too full lets wait till next frame

        //These lines tell each step/sample how much to increase or decrease by its a very small number that adds overtime
//        float volumeRiseStep = 1f - (float) Math.exp(-VOLUME_RISE_RATE / sampleRate);
//        float volumeFallStep = 1f - (float) Math.exp(-VOLUME_FALL_RATE / sampleRate);
//        float pitchRiseStep  = 1f - (float) Math.exp(-PITCH_RISE_RATE / sampleRate);
//        float pitchFallStep  = 1f - (float) Math.exp(-PITCH_FALL_RATE / sampleRate);

        for( int byteIndex = 0; byteIndex < bytesFree; byteIndex += BYTES_PER_SAMPLE) { //for every sample


//            //do we want to go to a different volume because we are slower or keep increasing
//            float volumeStep = targetVolume > currentVolume ? volumeRiseStep : volumeFallStep;
//            currentVolume += (targetVolume - currentVolume) * volumeStep;
//
//            //againm if we are going slower lower pitch else raise it
//            float pitchStep = targetPitch > currentPitch ? pitchRiseStep : pitchFallStep;
//            currentPitch += (targetPitch - currentPitch) * pitchStep;

            double mixedAmplitudes = 0;
            for (int i = 0; i < sounds.size(); i++){
                mixedAmplitudes += sounds.get(i).nextSample(sampleRate);
            }

            mixedAmplitudes *= masterVolume;//sets master volume
            short outputSample = (short) (Math.clamp(mixedAmplitudes, -32768, 32767)); //sets master volume since i.e 50% halves the waves amplitude
                                    //clamps it so we dont ever overflow that will make the sound super off

            outputBytes[byteIndex] = (byte) outputSample;//spilts the sample into 2 bytes since one sample is two bites
            outputBytes[byteIndex + 1] = (byte) (outputSample >> 8);//only want the latter half of the 2 bytes so if the bit >8 take those

        }

            //We write to the buffer sound card line with the bytes we want the offset and the length
            soundCardLine.write(outputBytes, 0, bytesFree);
    }

    public void engineSoundPitchChange(Player player){
        Sound engine = getSound("engine");
        if (engine==null) return;

        double speed = player.rigidBody.getMagnitude();
        double maxSpeed = 250;//pre-calculated
        double speedRatio = Math.min(speed/maxSpeed, 1.0);

        double inGear = 0;
        float startingPitch = 0;

            if (speedRatio <= 0.25) {//how far in gear are we?
                inGear =  (speedRatio) /0.25;
                startingPitch = 1.0f;
            } else if (speedRatio <= 0.5) {
                inGear = (speedRatio - 0.25) /0.25;
                startingPitch = 1.20f;
            } else if (speedRatio <= 0.75) {
                inGear =(speedRatio - 0.5) /0.25;
                startingPitch = 1.35f;
            } else {
                inGear =(speedRatio - 0.75) /0.25;
                startingPitch = 1.50f;
            }

        float pitch = (float)(startingPitch +(2.0f -startingPitch) * inGear);

        engine.setTargetPitch(pitch);
    }
    public void engineSoundVolumeChange(Player player){
        Sound engine = getSound("engine");
        if (engine==null) return;

        double speed = player.rigidBody.getMagnitude();
        double maxSpeed = 250;//pre-calculated
        double speedRatio = Math.min(speed/maxSpeed, 1.0);

        float volume = 0;

        //I created these functions for the speed curve in desmos

        if(speedRatio > 0 ){
            if (speedRatio <= 0.25 ){
                volume = (float) (((double) 1 /12) * Math.exp(4*speedRatio));
            } else if (speedRatio <= 0.5) {
                volume = (float) (((double) 1 /12) * Math.exp(3*speedRatio));
            } else if (speedRatio <= 0.75) {
                volume = (float) (((double) 1 /8) * Math.exp(2*speedRatio));
            }else{
                volume = (float) (((double) 1 /4) * Math.exp(speedRatio));
            }
        }
        engine.setTargetVolume(volume);
    }

    private float baseVolume(SoundEffect effect){
        return switch (effect) {
            case CRASH -> CRASH_VOLUME;
            case SQUISH -> SQUISH_VOLUME;
            case HONK -> HONK_VOLUME;
        };
    }

}



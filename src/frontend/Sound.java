package frontend;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;



/**
 * A Sound is one "voice": the decoded samples of a wav file plus where we are in it and how loud/fast it is playing.
 * The SoundManager mixes every playing Sound together and sends the result to the sound card.
 * NOTE: javax.sound can only read WAV/AIFF/AU files, it CANNOT read mp3s
 */
public class Sound {

    public String name;
    private short[] samples; //short is a primitive data type holding 2 bytes or 16 bits of info AI suggested this change to represent the wav as numbers
    private float sourceRate;     // sample rate of the original file
    private float rateRatio = -1;
    private boolean loops; // does the sound loop

    private double playbackPosition = 0;//the start
    private double trim = 0;

    private float currentVolume = 1; //default volume (1 = the file's original loudness)
    private float currentPitch = 1; //default pitch (1 = original speed, 2 = double speed and an octave higher)
    private float targetVolume = currentVolume;
    private float targetPitch = currentPitch;

    private final float VOLUME_RISE_RATE = 20f;
    private final float VOLUME_FALL_RATE = 8f;

    private final float PITCH_RISE_RATE = 20f;
    private final float PITCH_FALL_RATE = 8f;

    private boolean playing = false;
    private boolean stopWhenSilent = false; //used by fadeOut() so the sound stops once it reaches 0 volume

    /**
     * Sound constructor for creating a new sound
     * @param fileName the filepath for the sound
     * @param loops a boolean for if the sound loops
     */
    public Sound(String fileName, boolean loops){
        this.loops = loops;
        this.playing = true;
        this.name = fileName;
        try{
            loadWavAsMono16bit(fileName);
        } catch (Exception e) {
            System.err.println("Error loading file " + fileName + ": " + e.getMessage());
        }


    }
    /**
     * Sound constructor for creating a new sound
     * @param fileName the filepath for the sound
     * @param loops a boolean for if the sound loops
     * @param trim a trim to an audio to start later and end earlier; good for seamlessly looping audio
     */
    public Sound(String fileName, boolean loops, double trim){
        this.loops = loops;
        this.trim = trim;
        this.playing = true;
        this.name = fileName;
        try{
            loadWavAsMono16bit(fileName);
        } catch (Exception e) {
            System.err.println("Error loading file " + fileName + ": " + e.getMessage());
        }

    }
    /**
     * Makes a new voice that SHARES the samples of another sound (no reloading the file)
     * this lets the same sound effect play on top of itself i.e two squishes back to back
     * @param other the other sound to be copied
     */
    public Sound(Sound other){
        this.samples = other.samples;
        this.sourceRate = other.sourceRate;
        this.loops = other.loops;
        this.trim = other.trim;

    }

    /**
     * This takes the file converts each sample into 2 bytes or 16bits and averages the audio into mono
     * Using 2 bytes for more range in audio which is better quality so its not choppy or grainy
     * @param filePath the file path of the new sound
     * @throws Exception if for some reason it cant find the file
     */
    private void loadWavAsMono16bit(String filePath) throws Exception{
        //What I am about to do is super cryptic and lowlevel using help from AI(for helping me understand docs and for some math) and the docs for SourceDataLine I will attempt to create a smaller buffer to get "seamless" audio changes
        int channels;
        byte[] bytes;
        //try-with-resources closes both streams (and the open file handle) once the samples are read, even if reading fails
        try (AudioInputStream engineSoundFile = AudioSystem.getAudioInputStream(new File(filePath))) { //grabs the file path
            sourceRate = engineSoundFile.getFormat().getSampleRate(); //sample rate measures how many times a second a sound wave is measured
            channels = engineSoundFile.getFormat().getChannels(); // how many channels are in this file, we will convert to mono

            //This is the uncompressed format we want for the audio that is 16bits per sample. this is just numbers representing the sound
            AudioFormat pulseCodeModulation = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sourceRate,16,channels,channels*2,sourceRate,false);
            //This actually takes the format and the file and converts it into our bytes that we will read
            try (AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pulseCodeModulation, engineSoundFile)) {
                bytes = pcmStream.readAllBytes();
            }
        }
        short[] everySample = new short[bytes.length/2]; //Every 2 bytes is one sample so we combine the 2bytes into one sample

        //This converts the raw byte array into a short containing the samples as one entry
        //It also sorts by lowest byte first since that's what wav uses
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(everySample);

        //stereo is too complicated so we will use mono sampling
        //Takes all the samples and divides by channels 1 for mono or 2 for stereo and converts to correct size
        if (channels > 1){//if not already mono convert to mono
            samples = convertToMono(everySample, channels);
        }else{
            samples = everySample;
        }

        if (trim != 0) {//if there is a trim then trim
            int trimSamples = (int) (sourceRate * trim); //add a trim
            if (samples.length > trimSamples * 2 + 1) { // only if the clip is long enough meaning if the trim leaves samples left to use
                samples = java.util.Arrays.copyOfRange(samples, trimSamples, samples.length - trimSamples);
                                            //copy samples from the start of the trim and end early

            }
        }

    }

    /**
     * This takes in the samples and amount of channels and averages every amplitude to fit one mono channel
     * @param everySample the samples of the entire wav file
     * @param channels the channels in the sound file
     * @return the samples now mono and in one channel
     */
    private short[] convertToMono( short[] everySample, int channels){
        //takes the length of every sample and divides by channels to get the length of the new samples if it was mono
        short[] samples = new short[everySample.length/ channels];
        for (int i = 0; i <samples.length ; i++) {
            int amplitudeSum = 0;//sum of each channel's amplitude
            for(int channel = 0; channel < channels; channel++){ //loop through every channel
                amplitudeSum += everySample[i * channels + channel];//this finds the sample and checks all channels i.e L and R channel
                //this adds amplitude of each sample
            }
            samples[i] = (short)(amplitudeSum/channels); //The average of the samples so it sounds coherent
        }
        return samples;
    }

    /** Sets target pitch to then smoothly move to this position
     * @param targetPitch the new target position
     */
    public void setTargetPitch(float targetPitch) {
        this.targetPitch = targetPitch;
    }
    /** Sets target volume to then smoothly move to this position
     * @param targetVolume the new target position
     */
    public void setTargetVolume(float targetVolume) {
        this.targetVolume = targetVolume;
    }
    /** Sets pitch immediately to that pitch; no smoothing
     * @param pitch the new pitch
     */
    public void setImmediatePitch(float pitch) {
        this.currentPitch = pitch;
    }
    /** Sets volume immediately to that volume; no smoothing
     * @param volume the new volume
     */
    public void setImmediateVolume(float volume) {
        this.currentVolume = volume;
    }


    //---------------------------------------- playback controls ----------------------------------------

    //did the file actually load? (false if the path was wrong or it was an mp3)
    /**
     * Checks to see if the file was loaded
     * @return true if the file loaded; false otherwise
     */
    public boolean isLoaded(){
        return samples != null && samples.length > 1;
    }
    /**
     * Checks to see if the sound is playing
     * @return true if the sound is playing; false otherwise
     */
    public boolean isPlaying(){
        return playing;
    }

    /**
     * starts the sound from the beginning at its target volume (no fade in)
     */
    public void play(){
        if (!isLoaded()) return;
        playbackPosition = 0;
        currentVolume = targetVolume;
        currentPitch = targetPitch;
        stopWhenSilent = false;
        playing = true;
    }

    //cuts the sound off instantly
    public void stop(){
        playing = false;
    }

    //lowers the volume to 0 using the volume fall rate and then stops, avoids the "click" of cutting a sound mid wave
    public void fadeOut(){
        targetVolume = 0;
        stopWhenSilent = true;
    }


    /**
     * This is called by the sound manager to get the next sample in the sound
     * @param sampleRate the sampleRate of the soundManager to then sync the sounds sampleRate with the master
     * @return the amplitude of this sample
     */
    public double nextSample(float sampleRate){
        //based off pitch and playback position get the next portion to play of the sound
        if(playing){
            //this is only if we want to change the
            if(targetVolume != currentVolume){ // let's move the volume the right direction
                 float volumeRiseStep = 1f - (float) Math.exp(-VOLUME_RISE_RATE / sourceRate);
                 float volumeFallStep = 1f - (float) Math.exp(-VOLUME_FALL_RATE / sourceRate);
                 float volumeStep = targetVolume > currentVolume ? volumeRiseStep : volumeFallStep;
                 currentVolume += (targetVolume - currentVolume) * volumeStep;
            }

            if(targetPitch != currentPitch){ // lets move the pitch the right direction
                float pitchRiseStep = 1f - (float) Math.exp(-PITCH_RISE_RATE / sourceRate);
                float pitchFallStep = 1f - (float) Math.exp(-PITCH_FALL_RATE / sourceRate);
                float pitchStep = targetPitch > currentPitch ? pitchRiseStep : pitchFallStep;
                currentPitch += (targetPitch - currentPitch) * pitchStep;
            }
            //Todo progress to volume or pitch target if wanted

            int sampleStart = (int) playbackPosition;
            int sampleEnd = (sampleStart + 1);
            if (loops){
                sampleEnd = sampleEnd  % samples.length;// if it loops we want to wrap the sound around
            }else{

                if(sampleEnd >= samples.length){
                    sampleEnd = sampleStart;
                }
            }

            double fraction = playbackPosition - sampleStart; //how far between are we from samples
            //the blend between each sample based off on how far they are between
            double blended = samples[sampleStart] * (1 - fraction) + samples[sampleEnd] * fraction;

            if(rateRatio == -1){//if was never properly init
                rateRatio = sourceRate/sampleRate;
            }
            playbackPosition += currentPitch * rateRatio;//move to next sound pos
            if (playbackPosition >= samples.length) {
                if (loops) {
                    playbackPosition -= samples.length;   // wrap, keeping the leftover fraction
                } else {
                    playing = false;                       // done
                    playbackPosition = 0;                  // ready to play again
                }
            }
            return blended * currentVolume;
        }else{
            return 0;
        }
    }
}

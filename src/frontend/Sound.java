package frontend;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

//A Sound is one "voice": the decoded samples of a wav file plus where we are in it and how loud/fast it is playing.
//The SoundManager mixes every playing Sound together and sends the result to the sound card.
//NOTE: javax.sound can only read WAV/AIFF/AU files, it CANNOT read mp3s
public class Sound {

    private short[] samples; //short is a primitive data type holding 2 bytes or 16 bits of info AI suggested this cange to represent the wav as numbers
    private float sourceRate;     // sample rate of the original file
    private boolean loops; // does the sound loop

    private double playbackPosition = 0;//the start
    private double trim = 0;

    private float currentVolume = 1; //default volume (1 = the file's original loudness)
    private float currentPitch = 1; //default pitch (1 = original speed, 2 = double speed and an octave higher)
    private float targetVolume = currentVolume;
    private float targetPitch = currentPitch;

    //how fast (per second) the volume/pitch chase their targets. Bigger = snappier, smaller = smoother
    private float volumeRiseRate = 50f;
    private float volumeFallRate = 50f;
    private float pitchRiseRate = 50f;
    private float pitchFallRate = 50f;

    private boolean playing = false;
    private boolean stopWhenSilent = false; //used by fadeOut() so the sound stops once it reaches 0 volume


    public Sound(String filePath, boolean loops){
        this.loops = loops;
        try{
            loadWavAsMono16bit(filePath);
        } catch (Exception e) {
            System.err.println("Error loading file " + filePath + ": " + e.getMessage());
        }


    }
    public Sound(String filePath, boolean loops, double trim){
        this.loops = loops;
        this.trim = trim;
        try{
            loadWavAsMono16bit(filePath);
        } catch (Exception e) {
            System.err.println("Error loading file " + filePath + ": " + e.getMessage());
        }

    }

    //Makes a new voice that SHARES the samples of another sound (no reloading the file)
    //this lets the same sound effect play on top of itself i.e two squishes back to back
    public Sound(Sound other){
        this.samples = other.samples;
        this.sourceRate = other.sourceRate;
        this.loops = other.loops;
        this.trim = other.trim;
        this.volumeRiseRate = other.volumeRiseRate;
        this.volumeFallRate = other.volumeFallRate;
        this.pitchRiseRate = other.pitchRiseRate;
        this.pitchFallRate = other.pitchFallRate;
    }

    //This takes the file converts each sample into 2 bytes or 16bits and averages the audio into mono
    //Using 2 bytes for more range in audio which is better quality so its not choppy or grainy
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

        //This converts the raw byte array into a short containg the samples as one entry
        //It also sorts by lowest byte first since thats what wav uses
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

    private short[] convertToMono( short[] everySample, int channels){
        //takes the length of every sample and divides by channels to get the length of the new samples if it was mono
        short[] samples = new short[everySample.length/ channels];
        for (int i = 0; i <samples.length ; i++) {
            int amplitudeSum = 0;//sum of each channels amplitude
            for(int channel = 0; channel < channels; channel++){ //loop through every channel
                amplitudeSum += everySample[i * channels + channel];//this finds the sample and checks all channels i.e L and R channel
                //this adds amplitude of each sample
            }
            samples[i] = (short)(amplitudeSum/channels); //The average of the samples so it sounds coherent
        }
        return samples;
    }

    //---------------------------------------- playback controls ----------------------------------------

    //did the file actually load? (false if the path was wrong or it was an mp3)
    public boolean isLoaded(){
        return samples != null && samples.length > 1;
    }

    public boolean isPlaying(){
        return playing;
    }

    //starts the sound from the beginning at its target volume (no fade in)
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

    public void setTargetVolume(float volume){
        targetVolume = Math.max(0f, volume);
    }

    public void setTargetPitch(float pitch){
        targetPitch = Math.max(0.05f, pitch);//a pitch of 0 would freeze the sound in place
    }

    //sets volume instantly instead of easing towards it
    public void setVolumeNow(float volume){
        setTargetVolume(volume);
        currentVolume = targetVolume;
    }

    //sets pitch instantly instead of easing towards it
    public void setPitchNow(float pitch){
        setTargetPitch(pitch);
        currentPitch = targetPitch;
    }

    //how fast (per second) volume and pitch move towards their targets when going up vs down
    public void setSmoothing(float volumeRise, float volumeFall, float pitchRise, float pitchFall){
        this.volumeRiseRate = volumeRise;
        this.volumeFallRate = volumeFall;
        this.pitchRiseRate = pitchRise;
        this.pitchFallRate = pitchFall;
    }

    //---------------------------------------- mixing ----------------------------------------

    //Adds this sound's next 'sampleCount' samples ON TOP of whatever is already in the mix buffer
    //The mix uses ints instead of shorts so that adding loud sounds together can go past the short limit without wrapping,
    //the SoundManager clamps it back down at the end
    void mixInto(int[] mix, int sampleCount, float outputRate){
        if (!playing || !isLoaded()) return;

        //These lines tell each step/sample how much to increase or decrease by its a very small number that adds overtime
        float volumeRiseStep = 1f - (float) Math.exp(-volumeRiseRate / outputRate);
        float volumeFallStep = 1f - (float) Math.exp(-volumeFallRate / outputRate);
        float pitchRiseStep  = 1f - (float) Math.exp(-pitchRiseRate / outputRate);
        float pitchFallStep  = 1f - (float) Math.exp(-pitchFallRate / outputRate);

        //if the file was recorded at a different sample rate than the sound card we have to step through it faster/slower
        double rateRatio = sourceRate / outputRate;

        for (int i = 0; i < sampleCount; i++) {
            //do we want to go to a different volume because we are slower or keep increasing
            float volumeStep = targetVolume > currentVolume ? volumeRiseStep : volumeFallStep;
            currentVolume += (targetVolume - currentVolume) * volumeStep;

            //againm if we are going slower lower pitch else raise it
            float pitchStep = targetPitch > currentPitch ? pitchRiseStep : pitchFallStep;
            currentPitch += (targetPitch - currentPitch) * pitchStep;

            int lowerIndex = (int) playbackPosition;//drops sample to start of the sample
            int upperIndex = lowerIndex + 1;
            if (upperIndex >= samples.length) {
                upperIndex = loops ? 0 : lowerIndex; //wraps the sample if lowerIndex is the last but gets next
            }
            double fraction = playbackPosition - lowerIndex; //how far between are we from samples

            //now we lerp it
            double blended = samples[lowerIndex] * (1 - fraction) + samples[upperIndex] * fraction;
            mix[i] += (int) (blended * currentVolume); //sets volume since i.e 50% halves the waves amplitude

            playbackPosition += currentPitch * rateRatio;//advance through the sound since pitch == speed
            if (playbackPosition >= samples.length) {
                if (loops) {
                    playbackPosition %= samples.length;
                } else {
                    playing = false;//one shot sounds are done once they reach the end
                    return;
                }
            }

            if (stopWhenSilent && currentVolume < 0.001f) {
                playing = false;
                return;
            }
        }
    }
}

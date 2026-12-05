import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Random;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

final class SoundFX {
    enum Cue {
        SWAT, BRUSH, ZAP, COIN, UPGRADE, WARNING, VICTORY, LOSE, POKE, SELECT,
        SPEECH, SPLAT, HAIRDRYER, TROPHY
    }

    private static final int SAMPLE_RATE = 44_100;
    private static final int CHUNK_FRAMES = 256;
    private static final int MAX_PENDING = 8;
    private static final int MAX_VOICES = 5;
    private static final int MOTOR_FADE_FRAMES = SAMPLE_RATE / 32;

    private final ArrayDeque<Cue> pending = new ArrayDeque<>();
    private boolean muted;
    private boolean closed;
    private boolean unavailable;
    private boolean hairdryerEnabled;
    private int muteGeneration;
    private Thread worker;

    synchronized void play(Cue cue) {
        if (muted || closed || unavailable) {
            return;
        }
        if (cue == Cue.BRUSH && pending.peekLast() == Cue.BRUSH) {
            return;
        }
        if (cue == Cue.VICTORY || cue == Cue.LOSE) {
            pending.clear();
        }
        if (pending.size() == MAX_PENDING) {
            pending.removeFirst();
        }
        pending.addLast(cue);
        startWorker();
        notifyAll();
    }

    synchronized boolean isMuted() {
        return muted;
    }

    synchronized void toggleMuted() {
        muted = !muted;
        muteGeneration++;
        pending.clear();
        if (hairdryerEnabled && !muted) {
            startWorker();
        }
        notifyAll();
    }

    synchronized void setHairdryer(boolean enabled) {
        if (closed || enabled == hairdryerEnabled) {
            return;
        }
        hairdryerEnabled = enabled;
        if (enabled && !muted) {
            startWorker();
        }
        notifyAll();
    }

    synchronized void close() {
        closed = true;
        pending.clear();
        notifyAll();
    }

    private void startWorker() {
        if (worker == null && !closed && !unavailable) {
            worker = new Thread(this::runMixer, "dry-hard-audio");
            worker.setDaemon(true);
            worker.start();
        }
    }

    private void runMixer() {
        try (SourceDataLine line = openLine()) {
            if (line == null) {
                return;
            }
            line.start();
            mix(line);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ignored) {
            // A mixer can disappear while the game is running.
        } finally {
            synchronized (this) {
                unavailable = true;
                pending.clear();
            }
        }
    }

    private static SourceDataLine openLine() {
        // Some devices only accept 16-bit PCM. The generated samples stay 8-bit.
        AudioFormat[] formats = {
            new AudioFormat(SAMPLE_RATE, 8, 1, true, false),
            new AudioFormat(SAMPLE_RATE, 16, 1, true, false),
            new AudioFormat(SAMPLE_RATE, 16, 2, true, false)
        };
        for (AudioFormat format : formats) {
            SourceDataLine line = null;
            try {
                line = AudioSystem.getSourceDataLine(format);
                line.open(format, CHUNK_FRAMES * format.getFrameSize() * 4);
                return line;
            } catch (LineUnavailableException | IllegalArgumentException | SecurityException ignored) {
                if (line != null) {
                    line.close();
                }
            }
        }
        return null;
    }

    private void mix(SourceDataLine line) throws InterruptedException {
        EnumMap<Cue, byte[]> clips = new EnumMap<>(Cue.class);
        for (Cue cue : Cue.values()) {
            clips.put(cue, clip(cue));
        }
        ArrayList<Voice> voices = new ArrayList<>(MAX_VOICES);
        AudioFormat format = line.getFormat();
        int frameSize = format.getFrameSize();
        int bytesPerSample = frameSize / format.getChannels();
        byte[] buffer = new byte[CHUNK_FRAMES * frameSize];
        byte[] motorSamples = clips.get(Cue.HAIRDRYER);
        int motorGain = 0;
        int motorPosition = 0;
        int generation = 0;

        while (true) {
            boolean flush;
            int motorTarget;
            synchronized (this) {
                while (!closed && generation == muteGeneration && pending.isEmpty() && voices.isEmpty()
                        && motorGain == 0 && (!hairdryerEnabled || muted)) {
                    wait();
                }
                if (closed) {
                    break;
                }
                flush = generation != muteGeneration;
                if (flush) {
                    generation = muteGeneration;
                    voices.clear();
                    motorGain = 0;
                    motorPosition = 0;
                }
                motorTarget = hairdryerEnabled && !muted ? MOTOR_FADE_FRAMES : 0;
                for (Cue cue : pending) {
                    if (cue == Cue.VICTORY || cue == Cue.LOSE) {
                        voices.clear();
                    } else if (voices.size() == MAX_VOICES) {
                        voices.remove(0);
                    }
                    voices.add(new Voice(clips.get(cue)));
                }
                pending.clear();
            }

            if (flush) {
                line.flush();
            }
            if (voices.isEmpty() && motorGain == 0 && motorTarget == 0) {
                continue;
            }

            for (int frame = 0; frame < CHUNK_FRAMES; frame++) {
                motorGain += Integer.compare(motorTarget, motorGain);
                int sample = motorSamples[motorPosition] * motorGain / MOTOR_FADE_FRAMES;
                if (motorGain > 0) {
                    motorPosition = (motorPosition + 1) % motorSamples.length;
                } else {
                    motorPosition = 0;
                }
                for (Voice voice : voices) {
                    if (voice.position < voice.samples.length) {
                        sample += voice.samples[voice.position++];
                    }
                }
                sample = Math.max(-127, Math.min(127, sample));
                int limit = (frame + 1) * frameSize;
                for (int highByte = frame * frameSize + bytesPerSample - 1;
                        highByte < limit; highByte += bytesPerSample) {
                    buffer[highByte] = (byte) sample;
                }
            }
            voices.removeIf(voice -> voice.position == voice.samples.length);
            line.write(buffer, 0, buffer.length);
        }
        line.flush();
    }

    private static byte[] clip(Cue cue) {
        if (cue == Cue.HAIRDRYER) {
            return hairdryerLoop();
        }
        Note[] notes = switch (cue) {
            case SWAT -> new Note[] {noise(23, 55), slide(150, 70, 57, 38, 0.45)};
            case BRUSH -> new Note[] {slide(400, 180, 85, 23, 0.88)};
            case ZAP -> new Note[] {slide(1020, 280, 66, 40, 0.48), noise(45, 22)};
            case COIN -> new Note[] {tone(980, 48, 31), tone(1470, 76, 28)};
            case UPGRADE -> new Note[] {tone(523, 63, 34), tone(659, 63, 34), tone(1047, 125, 38)};
            case WARNING -> new Note[] {tone(740, 90, 45), tone(0, 75, 0), tone(740, 100, 45)};
            case VICTORY -> new Note[] {tone(523, 88, 39), tone(659, 88, 40), tone(784, 90, 41),
                    tone(1047, 170, 43), tone(784, 75, 35), tone(1047, 240, 43)};
            case LOSE -> new Note[] {tone(330, 135, 37), tone(262, 140, 35), slide(196, 115, 220, 37, 0.18)};
            case POKE -> new Note[] {slide(245, 90, 77, 37, 0.27)};
            case SELECT -> new Note[] {tone(590, 45, 28), tone(790, 52, 25)};
            case SPEECH -> new Note[] {slide(215, 152, 58, 29, 0.12)};
            case SPLAT -> new Note[] {noise(29, 60), slide(230, 78, 104, 47, 0.61), noise(70, 22)};
            case TROPHY -> new Note[] {tone(784, 62, 39), tone(1047, 73, 42), tone(1319, 148, 44)};
            case HAIRDRYER -> throw new AssertionError("The motor is a continuous loop");
        };

        int length = 0;
        for (Note note : notes) {
            length += note.frames();
        }
        byte[] data = new byte[length];
        Random random = new Random(6274L + cue.ordinal());
        int offset = 0;
        for (Note note : notes) {
            double phase = 0.0;
            int frames = note.frames();
            for (int frame = 0; frame < frames; frame++) {
                double progress = (double) frame / frames;
                double frequency = note.startHz + (note.endHz - note.startHz) * progress;
                phase += frequency / SAMPLE_RATE;
                phase -= Math.floor(phase);
                double square = phase < 0.5 ? 1.0 : -1.0;
                double white = random.nextDouble() * 2.0 - 1.0;
                double signal = square * (1.0 - note.noise) + white * note.noise;
                double envelope = Math.min(1.0, frame / (SAMPLE_RATE * 0.003));
                envelope *= (1.0 - progress) * (1.0 - progress * 0.55);
                data[offset++] = (byte) Math.round(signal * envelope * note.volume);
            }
        }
        return data;
    }

    private static byte[] hairdryerLoop() {
        byte[] data = new byte[SAMPLE_RATE * 3];
        Random random = new Random(3214);
        double hiss = 0;
        for (int frame = 0; frame < data.length; frame++) {
            double time = (double) frame / SAMPLE_RATE;
            double noise = random.nextDouble() * 2 - 1;
            hiss += (noise - hiss) * 0.32;
            double whirr = Math.sin(time * 2 * Math.PI * 108) > 0 ? 6 : -6;
            whirr += Math.sin(time * 2 * Math.PI * 515) * 3;
            double air = (hiss * 21 + noise * 5) * (0.9 + Math.sin(time * 2 * Math.PI * 7) * 0.1);
            data[frame] = (byte) Math.round(whirr + air);
        }
        return data;
    }

    private static Note tone(int hz, int milliseconds, int volume) {
        return slide(hz, hz, milliseconds, volume, 0.0);
    }

    private static Note noise(int milliseconds, int volume) {
        return slide(0, 0, milliseconds, volume, 1.0);
    }

    private static Note slide(int startHz, int endHz, int milliseconds, int volume, double noise) {
        return new Note(startHz, endHz, milliseconds, volume, noise);
    }

    private record Note(int startHz, int endHz, int milliseconds, int volume, double noise) {
        int frames() {
            return milliseconds * SAMPLE_RATE / 1000;
        }
    }

    private static final class Voice {
        final byte[] samples;
        int position;

        Voice(byte[] samples) {
            this.samples = samples;
        }
    }
}
